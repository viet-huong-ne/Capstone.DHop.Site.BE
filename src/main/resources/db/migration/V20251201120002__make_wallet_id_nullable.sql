-- ===========================
-- Migration: Make wallet_id nullable in wallet_transaction
-- Allow wallet_transaction to work with platform_wallet_id
-- ===========================

-- Make wallet_id nullable (it can be null if platform_wallet_id is set)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='wallet_transaction' 
        AND column_name='wallet_id' 
        AND is_nullable='NO'
    ) THEN
        ALTER TABLE wallet_transaction 
        ALTER COLUMN wallet_id DROP NOT NULL;
    END IF;
END $$;

