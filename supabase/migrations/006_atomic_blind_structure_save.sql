BEGIN;

CREATE OR REPLACE FUNCTION public.save_blind_structure(
    p_structure_id uuid,
    p_name text,
    p_description text,
    p_level_duration integer,
    p_levels jsonb
)
RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $function$
DECLARE
    v_structure_id uuid := p_structure_id;
    v_level_count integer;
BEGIN
    IF auth.uid() IS NULL OR NOT public.is_admin() THEN
        RAISE EXCEPTION 'Администраторские права необходимы.' USING ERRCODE = '42501';
    END IF;

    IF p_name IS NULL OR length(btrim(p_name)) = 0 OR p_level_duration IS NULL OR p_level_duration <= 0 THEN
        RAISE EXCEPTION 'Проверьте название и длительность структуры.' USING ERRCODE = '22023';
    END IF;

    IF p_levels IS NULL OR jsonb_typeof(p_levels) <> 'array' OR jsonb_array_length(p_levels) = 0 THEN
        RAISE EXCEPTION 'Структура должна содержать хотя бы один уровень.' USING ERRCODE = '22023';
    END IF;

    SELECT count(*) INTO v_level_count
    FROM jsonb_to_recordset(p_levels) AS level_data(
        level_number integer,
        duration_minutes integer,
        small_blind integer,
        big_blind integer,
        ante integer,
        is_break boolean
    );

    IF v_level_count <> jsonb_array_length(p_levels)
       OR EXISTS (
            SELECT 1
            FROM jsonb_to_recordset(p_levels) AS level_data(
                level_number integer,
                duration_minutes integer,
                small_blind integer,
                big_blind integer,
                ante integer,
                is_break boolean
            )
            WHERE level_number IS NULL
               OR duration_minutes IS NULL
               OR small_blind IS NULL
               OR big_blind IS NULL
               OR ante IS NULL
               OR level_number <= 0
               OR duration_minutes <= 0
               OR small_blind < 0
               OR big_blind <= 0
               OR ante < 0
               OR is_break IS NULL
       )
       OR EXISTS (
            SELECT 1
            FROM jsonb_to_recordset(p_levels) AS level_data(
                level_number integer,
                duration_minutes integer,
                small_blind integer,
                big_blind integer,
                ante integer,
                is_break boolean
            )
            GROUP BY level_number
            HAVING count(*) > 1
       )
       OR EXISTS (
            SELECT 1
            FROM jsonb_to_recordset(p_levels) AS level_data(
                level_number integer,
                duration_minutes integer,
                small_blind integer,
                big_blind integer,
                ante integer,
                is_break boolean
            )
            WHERE level_number > v_level_count
       ) THEN
        RAISE EXCEPTION 'Проверьте номера и параметры уровней.' USING ERRCODE = '22023';
    END IF;

    IF v_structure_id IS NULL THEN
        v_structure_id := gen_random_uuid();
    END IF;

    INSERT INTO public.blind_structures (id, name, description, level_duration, created_by)
    VALUES (v_structure_id, btrim(p_name), nullif(btrim(coalesce(p_description, '')), ''), p_level_duration, auth.uid())
    ON CONFLICT (id) DO UPDATE
    SET name = EXCLUDED.name,
        description = EXCLUDED.description,
        level_duration = EXCLUDED.level_duration;

    DELETE FROM public.blind_levels WHERE structure_id = v_structure_id;

    INSERT INTO public.blind_levels (
        structure_id,
        level_number,
        duration_minutes,
        small_blind,
        big_blind,
        ante,
        is_break
    )
    SELECT
        v_structure_id,
        level_data.level_number,
        level_data.duration_minutes,
        level_data.small_blind,
        level_data.big_blind,
        level_data.ante,
        level_data.is_break
    FROM jsonb_to_recordset(p_levels) AS level_data(
        level_number integer,
        duration_minutes integer,
        small_blind integer,
        big_blind integer,
        ante integer,
        is_break boolean
    )
    ORDER BY level_data.level_number;

    RETURN v_structure_id;
END;
$function$;

REVOKE ALL ON FUNCTION public.save_blind_structure(uuid, text, text, integer, jsonb) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.save_blind_structure(uuid, text, text, integer, jsonb) FROM anon;
GRANT EXECUTE ON FUNCTION public.save_blind_structure(uuid, text, text, integer, jsonb) TO authenticated;

COMMIT;
