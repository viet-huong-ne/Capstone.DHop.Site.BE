-- ===========================
-- Migration: Add new fields to complain table
-- complain_type, refund_amount, refund_percentage
-- ===========================

-- 1. Add complain_type column
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='complain_type'
        ) THEN
            ALTER TABLE complain ADD COLUMN complain_type VARCHAR(50);
        END IF;
    END$$;

-- 2. Add refund_amount column
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='refund_amount'
        ) THEN
            ALTER TABLE complain ADD COLUMN refund_amount DECIMAL(15, 2);
        END IF;
    END$$;

-- 3. Add refund_percentage column
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='refund_percentage'
        ) THEN
            ALTER TABLE complain ADD COLUMN refund_percentage INTEGER;
        END IF;
    END$$;

-- 4. Update evidence_url to TEXT type to support JSON array
DO $$
    BEGIN
        IF EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='evidence_url' 
            AND data_type != 'text'
        ) THEN
            ALTER TABLE complain ALTER COLUMN evidence_url TYPE TEXT;
        END IF;
    END$$;

-- 5. Create index for complain_type for better query performance
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_class c
            JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE c.relname = 'idx_complain_type' AND c.relkind = 'i'
        ) THEN
            CREATE INDEX idx_complain_type ON complain (complain_type);
        END IF;
    END$$;

