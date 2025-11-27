-- ===========================
-- Migration: Add foreign keys to complain table for payment and wallet_transaction
-- and remove available_complain column
-- ===========================

-- 1. Add payment_id column to complain table if it doesn't exist
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='payment_id'
        ) THEN
            ALTER TABLE complain ADD COLUMN payment_id BIGINT;
        END IF;
    END$$;

-- 2. Add wallet_transaction_id column to complain table if it doesn't exist
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='wallet_transaction_id'
        ) THEN
            ALTER TABLE complain ADD COLUMN wallet_transaction_id BIGINT;
        END IF;
    END$$;

-- 3. Add foreign key constraint for payment_id
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.table_constraints
            WHERE table_name='complain' AND constraint_name='fk_complain_payment'
        ) THEN
            ALTER TABLE complain
                ADD CONSTRAINT fk_complain_payment 
                FOREIGN KEY (payment_id) REFERENCES payment (id) ON DELETE SET NULL;
        END IF;
    END$$;

-- 4. Add foreign key constraint for wallet_transaction_id
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.table_constraints
            WHERE table_name='complain' AND constraint_name='fk_complain_wallet_transaction'
        ) THEN
            ALTER TABLE complain
                ADD CONSTRAINT fk_complain_wallet_transaction 
                FOREIGN KEY (wallet_transaction_id) REFERENCES wallet_transaction (id) ON DELETE SET NULL;
        END IF;
    END$$;

-- 5. Create indexes for better query performance
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_class c
            JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE c.relname = 'idx_complain_payment_id' AND c.relkind = 'i'
        ) THEN
            CREATE INDEX idx_complain_payment_id ON complain (payment_id);
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM pg_class c
            JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE c.relname = 'idx_complain_wallet_transaction_id' AND c.relkind = 'i'
        ) THEN
            CREATE INDEX idx_complain_wallet_transaction_id ON complain (wallet_transaction_id);
        END IF;
    END$$;

-- 6. Remove available_complain column from complain table
DO $$
    BEGIN
        IF EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='available_complain'
        ) THEN
            ALTER TABLE complain DROP COLUMN available_complain;
        END IF;
    END$$;

