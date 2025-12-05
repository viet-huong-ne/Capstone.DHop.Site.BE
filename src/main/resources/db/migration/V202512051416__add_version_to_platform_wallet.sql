-- ===========================
-- Migration: Add version column for PlatformWallet optimistic locking
-- ===========================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'platform_wallet'
          AND column_name = 'version'
    ) THEN
        ALTER TABLE platform_wallet
            ADD COLUMN version BIGINT DEFAULT 0 NOT NULL;
    END IF;
END $$;


