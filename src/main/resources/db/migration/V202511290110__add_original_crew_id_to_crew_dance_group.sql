-- ===========================
-- Migration: Add original_crew_id to crew_dance_group table
-- This field links booking crew members to their original crew member records
-- ===========================

-- 1. Add original_crew_id column (nullable, self-referencing FK)
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='crew_dance_group' AND column_name='original_crew_id'
        ) THEN
            ALTER TABLE crew_dance_group ADD COLUMN original_crew_id BIGINT;
        END IF;
    END$$;

-- 2. Add foreign key constraint
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_constraint
            WHERE conname = 'fk_crew_dance_group_original_crew'
        ) THEN
            ALTER TABLE crew_dance_group
            ADD CONSTRAINT fk_crew_dance_group_original_crew
            FOREIGN KEY (original_crew_id) REFERENCES crew_dance_group(id);
        END IF;
    END$$;

-- 3. Create index for better query performance
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_class c
            JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE c.relname = 'idx_crew_dance_group_original_crew_id' AND c.relkind = 'i'
        ) THEN
            CREATE INDEX idx_crew_dance_group_original_crew_id ON crew_dance_group (original_crew_id);
        END IF;
    END$$;

