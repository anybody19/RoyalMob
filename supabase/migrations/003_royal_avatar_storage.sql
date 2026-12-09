BEGIN;

INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES ('royal-avatars', 'royal-avatars', false, 5242880, ARRAY['image/jpeg', 'image/png', 'image/webp']::text[])
ON CONFLICT (id)
DO UPDATE SET
    name = EXCLUDED.name,
    public = EXCLUDED.public,
    file_size_limit = EXCLUDED.file_size_limit,
    allowed_mime_types = EXCLUDED.allowed_mime_types;

DROP POLICY IF EXISTS "ROYAL authenticated read referenced avatars" ON storage.objects;
DROP POLICY IF EXISTS "ROYAL avatar owners upload" ON storage.objects;
DROP POLICY IF EXISTS "ROYAL avatar owners replace" ON storage.objects;
DROP POLICY IF EXISTS "ROYAL avatar owners delete" ON storage.objects;

CREATE POLICY "ROYAL authenticated read referenced avatars"
ON storage.objects
FOR SELECT
TO authenticated
USING (
    bucket_id = 'royal-avatars'
    AND (
        (storage.foldername(name))[1] = (SELECT auth.uid())::text
        OR EXISTS (
            SELECT 1
            FROM public.profiles AS p
            WHERE p.avatar_url = storage.objects.name
        )
    )
);

CREATE POLICY "ROYAL avatar owners upload"
ON storage.objects
FOR INSERT
TO authenticated
WITH CHECK (
    bucket_id = 'royal-avatars'
    AND (storage.foldername(name))[1] = (SELECT auth.uid())::text
);

CREATE POLICY "ROYAL avatar owners replace"
ON storage.objects
FOR UPDATE
TO authenticated
USING (
    bucket_id = 'royal-avatars'
    AND (storage.foldername(name))[1] = (SELECT auth.uid())::text
)
WITH CHECK (
    bucket_id = 'royal-avatars'
    AND (storage.foldername(name))[1] = (SELECT auth.uid())::text
);

CREATE POLICY "ROYAL avatar owners delete"
ON storage.objects
FOR DELETE
TO authenticated
USING (
    bucket_id = 'royal-avatars'
    AND (storage.foldername(name))[1] = (SELECT auth.uid())::text
);

COMMIT;
