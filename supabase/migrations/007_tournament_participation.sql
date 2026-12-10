BEGIN;

CREATE TABLE IF NOT EXISTS public.tournament_participants (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    tournament_id uuid NOT NULL REFERENCES public.tournaments(id) ON DELETE CASCADE,
    player_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE RESTRICT,
    registration_id uuid REFERENCES public.registrations(id) ON DELETE SET NULL,
    status text NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'eliminated')),
    confirmed_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    eliminated_at timestamptz,
    reentry_count integer NOT NULL DEFAULT 0 CHECK (reentry_count >= 0),
    addon_count integer NOT NULL DEFAULT 0 CHECK (addon_count >= 0),
    bounty_count integer NOT NULL DEFAULT 0 CHECK (bounty_count >= 0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    UNIQUE (tournament_id, player_id),
    CHECK ((status = 'eliminated' AND eliminated_at IS NOT NULL) OR (status = 'active' AND eliminated_at IS NULL))
);

CREATE INDEX IF NOT EXISTS idx_tournament_participants_player
ON public.tournament_participants(player_id);

CREATE INDEX IF NOT EXISTS idx_tournament_participants_active
ON public.tournament_participants(tournament_id, status);

ALTER TABLE public.tournament_participants ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Admins view tournament participants" ON public.tournament_participants;
CREATE POLICY "Admins view tournament participants"
ON public.tournament_participants
FOR SELECT
TO authenticated
USING (public.is_admin());

REVOKE ALL ON TABLE public.tournament_participants FROM PUBLIC;
REVOKE ALL ON TABLE public.tournament_participants FROM anon;
REVOKE ALL ON TABLE public.tournament_participants FROM authenticated;
GRANT SELECT ON TABLE public.tournament_participants TO authenticated;

CREATE OR REPLACE FUNCTION public.admin_confirm_tournament_participant(
    p_tournament_id uuid,
    p_player_id uuid
)
RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $function$
DECLARE
    v_max_players integer;
    v_status text;
    v_id uuid;
BEGIN
    IF auth.uid() IS NULL OR NOT public.is_admin() THEN
        RAISE EXCEPTION 'Администраторские права необходимы.' USING ERRCODE = '42501';
    END IF;

    SELECT max_players, status
    INTO v_max_players, v_status
    FROM public.tournaments
    WHERE id = p_tournament_id
    FOR UPDATE;

    IF NOT FOUND OR v_status NOT IN ('upcoming', 'active') THEN
        RAISE EXCEPTION 'Турнир недоступен для добавления участника.' USING ERRCODE = '22023';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM public.profiles WHERE id = p_player_id) THEN
        RAISE EXCEPTION 'Профиль игрока не найден.' USING ERRCODE = '22023';
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM public.tournament_participants
        WHERE tournament_id = p_tournament_id AND player_id = p_player_id
    )
    AND NOT EXISTS (
        SELECT 1 FROM public.registrations
        WHERE tournament_id = p_tournament_id AND player_id = p_player_id AND status = 'registered'
    )
    AND (
        SELECT count(*)
        FROM (
            SELECT player_id FROM public.registrations WHERE tournament_id = p_tournament_id AND status = 'registered'
            UNION
            SELECT player_id FROM public.tournament_participants WHERE tournament_id = p_tournament_id
        ) reserved
    ) >= v_max_players THEN
        RAISE EXCEPTION 'В турнире нет свободных мест.' USING ERRCODE = '23514';
    END IF;

    INSERT INTO public.tournament_participants AS existing (tournament_id, player_id, registration_id)
    VALUES (
        p_tournament_id,
        p_player_id,
        (SELECT id FROM public.registrations WHERE tournament_id = p_tournament_id AND player_id = p_player_id AND status = 'registered' LIMIT 1)
    )
    ON CONFLICT (tournament_id, player_id) DO UPDATE
    SET registration_id = coalesce(existing.registration_id, EXCLUDED.registration_id),
        updated_at = clock_timestamp()
    RETURNING id INTO v_id;

    RETURN v_id;
END;
$function$;

CREATE OR REPLACE FUNCTION public.admin_record_tournament_reentry(
    p_tournament_id uuid,
    p_player_id uuid
)
RETURNS integer
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $function$
DECLARE
    v_allowed boolean;
    v_max_reentries integer;
    v_status text;
    v_count integer;
BEGIN
    IF auth.uid() IS NULL OR NOT public.is_admin() THEN
        RAISE EXCEPTION 'Администраторские права необходимы.' USING ERRCODE = '42501';
    END IF;

    SELECT reentry_allowed, max_reentries, status
    INTO v_allowed, v_max_reentries, v_status
    FROM public.tournaments
    WHERE id = p_tournament_id
    FOR UPDATE;

    IF NOT FOUND OR NOT v_allowed OR v_status <> 'active' THEN
        RAISE EXCEPTION 'Re-entry сейчас недоступен.' USING ERRCODE = '22023';
    END IF;

    UPDATE public.tournament_participants
    SET reentry_count = reentry_count + 1,
        status = 'active',
        eliminated_at = NULL,
        updated_at = clock_timestamp()
    WHERE tournament_id = p_tournament_id
      AND player_id = p_player_id
      AND status = 'eliminated'
      AND (v_max_reentries IS NULL OR reentry_count < v_max_reentries)
    RETURNING reentry_count INTO v_count;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Игрок не выбыл или достигнут лимит Re-entry.' USING ERRCODE = '23514';
    END IF;

    RETURN v_count;
END;
$function$;

CREATE OR REPLACE FUNCTION public.admin_record_tournament_addon(
    p_tournament_id uuid,
    p_player_id uuid
)
RETURNS integer
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $function$
DECLARE
    v_allowed boolean;
    v_status text;
    v_count integer;
BEGIN
    IF auth.uid() IS NULL OR NOT public.is_admin() THEN
        RAISE EXCEPTION 'Администраторские права необходимы.' USING ERRCODE = '42501';
    END IF;

    SELECT addon_allowed, status
    INTO v_allowed, v_status
    FROM public.tournaments
    WHERE id = p_tournament_id
    FOR UPDATE;

    IF NOT FOUND OR NOT v_allowed OR v_status <> 'active' THEN
        RAISE EXCEPTION 'Add-on сейчас недоступен.' USING ERRCODE = '22023';
    END IF;

    UPDATE public.tournament_participants
    SET addon_count = addon_count + 1,
        updated_at = clock_timestamp()
    WHERE tournament_id = p_tournament_id
      AND player_id = p_player_id
      AND status = 'active'
      AND addon_count = 0
    RETURNING addon_count INTO v_count;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Игрок не участвует или Add-on уже учтён.' USING ERRCODE = '23514';
    END IF;

    RETURN v_count;
END;
$function$;

CREATE OR REPLACE FUNCTION public.admin_record_tournament_bounty(
    p_tournament_id uuid,
    p_player_id uuid
)
RETURNS integer
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $function$
DECLARE
    v_count integer;
BEGIN
    IF auth.uid() IS NULL OR NOT public.is_admin() THEN
        RAISE EXCEPTION 'Администраторские права необходимы.' USING ERRCODE = '42501';
    END IF;

    UPDATE public.tournament_participants
    SET bounty_count = bounty_count + 1,
        updated_at = clock_timestamp()
    WHERE tournament_id = p_tournament_id
      AND player_id = p_player_id
      AND status = 'active'
    RETURNING bounty_count INTO v_count;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Активный участник не найден.' USING ERRCODE = 'P0002';
    END IF;

    RETURN v_count;
END;
$function$;

CREATE OR REPLACE FUNCTION public.admin_set_tournament_participant_eliminated(
    p_tournament_id uuid,
    p_player_id uuid,
    p_eliminated boolean
)
RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $function$
BEGIN
    IF auth.uid() IS NULL OR NOT public.is_admin() THEN
        RAISE EXCEPTION 'Администраторские права необходимы.' USING ERRCODE = '42501';
    END IF;

    UPDATE public.tournament_participants
    SET status = CASE WHEN p_eliminated THEN 'eliminated' ELSE 'active' END,
        eliminated_at = CASE WHEN p_eliminated THEN clock_timestamp() ELSE NULL END,
        updated_at = clock_timestamp()
    WHERE tournament_id = p_tournament_id
      AND player_id = p_player_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Участник турнира не найден.' USING ERRCODE = 'P0002';
    END IF;
END;
$function$;

REVOKE ALL ON FUNCTION public.admin_confirm_tournament_participant(uuid, uuid) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.admin_confirm_tournament_participant(uuid, uuid) FROM anon;
GRANT EXECUTE ON FUNCTION public.admin_confirm_tournament_participant(uuid, uuid) TO authenticated;

REVOKE ALL ON FUNCTION public.admin_record_tournament_reentry(uuid, uuid) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.admin_record_tournament_reentry(uuid, uuid) FROM anon;
GRANT EXECUTE ON FUNCTION public.admin_record_tournament_reentry(uuid, uuid) TO authenticated;

REVOKE ALL ON FUNCTION public.admin_record_tournament_addon(uuid, uuid) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.admin_record_tournament_addon(uuid, uuid) FROM anon;
GRANT EXECUTE ON FUNCTION public.admin_record_tournament_addon(uuid, uuid) TO authenticated;

REVOKE ALL ON FUNCTION public.admin_record_tournament_bounty(uuid, uuid) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.admin_record_tournament_bounty(uuid, uuid) FROM anon;
GRANT EXECUTE ON FUNCTION public.admin_record_tournament_bounty(uuid, uuid) TO authenticated;

REVOKE ALL ON FUNCTION public.admin_set_tournament_participant_eliminated(uuid, uuid, boolean) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.admin_set_tournament_participant_eliminated(uuid, uuid, boolean) FROM anon;
GRANT EXECUTE ON FUNCTION public.admin_set_tournament_participant_eliminated(uuid, uuid, boolean) TO authenticated;

COMMIT;
