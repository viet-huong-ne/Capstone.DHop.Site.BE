-- ===========================
-- Migration: Add platform_wallet_id to wallet_transaction
-- Allow wallet_transaction to track platform wallet transactions
-- ===========================

-- Add platform_wallet_id column to wallet_transaction (nullable)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='wallet_transaction' AND column_name='platform_wallet_id'
    ) THEN
        ALTER TABLE wallet_transaction 
        ADD COLUMN platform_wallet_id BIGINT;
        
        -- Add foreign key constraint
        ALTER TABLE wallet_transaction
        ADD CONSTRAINT fk_wallet_transaction_platform_wallet
        FOREIGN KEY (platform_wallet_id) REFERENCES platform_wallet(id);
    END IF;
END $$;

