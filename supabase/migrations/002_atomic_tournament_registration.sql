BEGIN;

DROP POLICY IF EXISTS "Players create their own registrations" ON public.registrations;
DROP POLICY IF EXISTS "Players cancel their registrations" ON public.registrations;

REVOKE INSERT, UPDATE, DELETE, TRUNCATE, REFERENCES, TRIGGER ON TABLE public.registrations FROM PUBLIC, anon, authenticated;

CREATE OR REPLACE FUNCTION public.register_for_tournament(p_tournament_id uuid)
RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $function$
DECLARE
    v_user_id uuid := auth.uid();
    v_email_confirmed_at timestamptz;
    v_nickname text;
    v_tournament_status text;
    v_start_time timestamptz;
    v_max_players integer;
    v_registration_id uuid;
    v_registration_status text;
    v_registered_count bigint;
BEGIN
    IF v_user_id IS NULL THEN
        RAISE EXCEPTION 'Требуется войти в аккаунт.' USING ERRCODE = '28000';
    END IF;

    SELECT u.email_confirmed_at
    INTO v_email_confirmed_at
    FROM auth.users AS u
    WHERE u.id = v_user_id;

    IF v_email_confirmed_at IS NULL THEN
        RAISE EXCEPTION 'Сначала подтвердите электронную почту.' USING ERRCODE = '42501';
    END IF;

    SELECT p.nickname
    INTO v_nickname
    FROM public.profiles AS p
    WHERE p.id = v_user_id;

    IF v_nickname IS NULL OR v_nickname = '' OR left(lower(v_nickname), 7) = 'player_' THEN
        RAISE EXCEPTION 'Сначала выберите никнейм в профиле.' USING ERRCODE = '42501';
    END IF;

    SELECT t.status, t.start_time, t.max_players
    INTO v_tournament_status, v_start_time, v_max_players
    FROM public.tournaments AS t
    WHERE t.id = p_tournament_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Турнир не найден.' USING ERRCODE = 'P0002';
    END IF;

    IF v_tournament_status <> 'upcoming' THEN
        RAISE EXCEPTION 'Статус турнира не позволяет записаться.' USING ERRCODE = '22023';
    END IF;

    IF v_start_time <= clock_timestamp() THEN
        RAISE EXCEPTION 'Время начала турнира уже наступило.' USING ERRCODE = '22023';
    END IF;

    SELECT r.id, r.status
    INTO v_registration_id, v_registration_status
    FROM public.registrations AS r
    WHERE r.tournament_id = p_tournament_id
      AND r.player_id = v_user_id
    FOR UPDATE;

    IF v_registration_status = 'registered' THEN
        RETURN v_registration_id;
    END IF;

    SELECT count(*)
    INTO v_registered_count
    FROM public.registrations AS r
    WHERE r.tournament_id = p_tournament_id
      AND r.status = 'registered';

    IF v_registered_count >= v_max_players THEN
        RAISE EXCEPTION 'В турнире больше нет свободных мест.' USING ERRCODE = 'P0001';
    END IF;

    INSERT INTO public.registrations (tournament_id, player_id, registered_at, status)
    VALUES (p_tournament_id, v_user_id, clock_timestamp(), 'registered')
    ON CONFLICT (tournament_id, player_id)
    DO UPDATE SET status = 'registered', registered_at = clock_timestamp()
    WHERE public.registrations.status = 'cancelled'
    RETURNING id INTO v_registration_id;

    IF v_registration_id IS NULL THEN
        RAISE EXCEPTION 'Не удалось сохранить запись на турнир.' USING ERRCODE = 'P0001';
    END IF;

    RETURN v_registration_id;
END
$function$;

CREATE OR REPLACE FUNCTION public.cancel_tournament_registration(p_tournament_id uuid)
RETURNS boolean
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $function$
DECLARE
    v_user_id uuid := auth.uid();
BEGIN
    IF v_user_id IS NULL THEN
        RAISE EXCEPTION 'Требуется войти в аккаунт.' USING ERRCODE = '28000';
    END IF;

    PERFORM 1
    FROM public.tournaments AS t
    WHERE t.id = p_tournament_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Турнир не найден.' USING ERRCODE = 'P0002';
    END IF;

    UPDATE public.registrations AS r
    SET status = 'cancelled'
    WHERE r.tournament_id = p_tournament_id
      AND r.player_id = v_user_id
      AND r.status = 'registered';

    RETURN FOUND;
END
$function$;

REVOKE ALL ON FUNCTION public.register_for_tournament(uuid) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.register_for_tournament(uuid) TO authenticated;
REVOKE ALL ON FUNCTION public.cancel_tournament_registration(uuid) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.cancel_tournament_registration(uuid) TO authenticated;

COMMIT;
