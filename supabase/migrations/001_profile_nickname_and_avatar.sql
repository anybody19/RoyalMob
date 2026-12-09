BEGIN;

DO $block$
DECLARE
    v_conflict_groups bigint;
BEGIN
    SELECT count(*)
    INTO v_conflict_groups
    FROM (
        SELECT lower(nickname)
        FROM public.profiles
        GROUP BY lower(nickname)
        HAVING count(*) > 1
    ) AS conflicts;

    IF v_conflict_groups > 0 THEN
        RAISE EXCEPTION 'Найдено групп конфликтующих никнеймов без учёта регистра: %', v_conflict_groups;
    END IF;
END
$block$;

CREATE UNIQUE INDEX IF NOT EXISTS profiles_nickname_lower_key
ON public.profiles (lower(nickname));

REVOKE INSERT, UPDATE, DELETE, TRUNCATE, REFERENCES, TRIGGER ON TABLE public.profiles FROM PUBLIC, anon, authenticated;
REVOKE UPDATE (nickname, avatar_url, role) ON TABLE public.profiles FROM PUBLIC, anon, authenticated;

CREATE OR REPLACE FUNCTION public.set_my_nickname(p_nickname text)
RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $function$
DECLARE
    v_user_id uuid := auth.uid();
    v_email_confirmed_at timestamptz;
    v_nickname text := btrim(p_nickname);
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

    IF v_nickname IS NULL OR v_nickname !~ '^[[:alnum:]_.-]{3,20}$' THEN
        RAISE EXCEPTION 'Никнейм должен содержать от 3 до 20 допустимых символов.' USING ERRCODE = '22023';
    END IF;

    IF left(lower(v_nickname), 7) = 'player_' THEN
        RAISE EXCEPTION 'Префикс player_ зарезервирован для профилей без никнейма.' USING ERRCODE = '22023';
    END IF;

    UPDATE public.profiles
    SET nickname = v_nickname
    WHERE id = v_user_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Профиль пользователя не найден.' USING ERRCODE = 'P0002';
    END IF;
EXCEPTION
    WHEN unique_violation THEN
        RAISE EXCEPTION 'Этот никнейм уже занят.' USING ERRCODE = '23505';
END
$function$;

REVOKE ALL ON FUNCTION public.set_my_nickname(text) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.set_my_nickname(text) TO authenticated;

CREATE OR REPLACE FUNCTION public.set_my_avatar(p_object_path text DEFAULT NULL)
RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $function$
DECLARE
    v_user_id uuid := auth.uid();
    v_email_confirmed_at timestamptz;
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

    IF p_object_path IS NOT NULL THEN
        IF p_object_path !~ ('^' || v_user_id::text || '/[0-9a-fA-F-]{36}\.(jpg|png|webp)$') THEN
            RAISE EXCEPTION 'Недопустимый путь аватара.' USING ERRCODE = '22023';
        END IF;

        IF NOT EXISTS (
            SELECT 1
            FROM storage.objects AS o
            WHERE o.bucket_id = 'royal-avatars'
              AND o.name = p_object_path
        ) THEN
            RAISE EXCEPTION 'Файл аватара не найден.' USING ERRCODE = 'P0002';
        END IF;
    END IF;

    UPDATE public.profiles
    SET avatar_url = p_object_path
    WHERE id = v_user_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Профиль пользователя не найден.' USING ERRCODE = 'P0002';
    END IF;
END
$function$;

REVOKE ALL ON FUNCTION public.set_my_avatar(text) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.set_my_avatar(text) TO authenticated;

COMMIT;
