BEGIN;

ALTER TABLE public.tournaments
ADD COLUMN IF NOT EXISTS blind_structure_id uuid REFERENCES public.blind_structures(id) ON DELETE SET NULL;

ALTER TABLE public.tournament_results
ADD COLUMN IF NOT EXISTS bounty_count integer;

DO $block$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'tournament_results'
          AND column_name = 'published_at'
    ) THEN
        ALTER TABLE public.tournament_results
        ADD COLUMN published_at timestamptz;

        UPDATE public.tournament_results
        SET published_at = coalesce(created_at, clock_timestamp());
    END IF;
END
$block$;

DO $block$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'public.tournament_results'::regclass
          AND conname = 'tournament_results_bounty_count_check'
    ) THEN
        ALTER TABLE public.tournament_results
        ADD CONSTRAINT tournament_results_bounty_count_check
        CHECK (bounty_count IS NULL OR bounty_count >= 0);
    END IF;
END
$block$;

CREATE INDEX IF NOT EXISTS idx_tournaments_blind_structure
ON public.tournaments (blind_structure_id);

CREATE INDEX IF NOT EXISTS idx_tournament_results_published_tournament
ON public.tournament_results (tournament_id)
WHERE published_at IS NOT NULL;

DROP POLICY IF EXISTS "Authenticated users view tournament results" ON public.tournament_results;

CREATE POLICY "Authenticated users view tournament results"
ON public.tournament_results
FOR SELECT
TO authenticated
USING (published_at IS NOT NULL OR public.is_admin());

COMMIT;
