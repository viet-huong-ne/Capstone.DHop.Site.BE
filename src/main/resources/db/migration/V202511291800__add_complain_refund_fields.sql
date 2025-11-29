-- ===========================
-- Migration: Add refund distribution fields to complain table
-- Supports 3-part refund: Platform, Provider, Customer
-- ===========================

-- 1. Add platform refund fields
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='platform_refund_percentage'
        ) THEN
            ALTER TABLE complain ADD COLUMN platform_refund_percentage INTEGER;
        END IF;
    END$$;

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='platform_refund_amount'
        ) THEN
            ALTER TABLE complain ADD COLUMN platform_refund_amount DECIMAL(15, 2);
        END IF;
    END$$;

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='platform_refund_transaction_id'
        ) THEN
            ALTER TABLE complain ADD COLUMN platform_refund_transaction_id BIGINT;
        END IF;
    END$$;

-- 2. Add provider refund fields
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='provider_refund_percentage'
        ) THEN
            ALTER TABLE complain ADD COLUMN provider_refund_percentage INTEGER;
        END IF;
    END$$;

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='provider_refund_amount'
        ) THEN
            ALTER TABLE complain ADD COLUMN provider_refund_amount DECIMAL(15, 2);
        END IF;
    END$$;

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='provider_refund_transaction_id'
        ) THEN
            ALTER TABLE complain ADD COLUMN provider_refund_transaction_id BIGINT;
        END IF;
    END$$;

-- 3. Add customer refund fields
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='customer_refund_percentage'
        ) THEN
            ALTER TABLE complain ADD COLUMN customer_refund_percentage INTEGER;
        END IF;
    END$$;

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='customer_refund_amount'
        ) THEN
            ALTER TABLE complain ADD COLUMN customer_refund_amount DECIMAL(15, 2);
        END IF;
    END$$;

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='customer_refund_transaction_id'
        ) THEN
            ALTER TABLE complain ADD COLUMN customer_refund_transaction_id BIGINT;
        END IF;
    END$$;

-- 4. Add foreign key constraints
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_constraint
            WHERE conname = 'fk_complain_platform_refund_transaction'
        ) THEN
            ALTER TABLE complain
            ADD CONSTRAINT fk_complain_platform_refund_transaction
            FOREIGN KEY (platform_refund_transaction_id) REFERENCES wallet_transaction(id);
        END IF;
    END$$;

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_constraint
            WHERE conname = 'fk_complain_provider_refund_transaction'
        ) THEN
            ALTER TABLE complain
            ADD CONSTRAINT fk_complain_provider_refund_transaction
            FOREIGN KEY (provider_refund_transaction_id) REFERENCES wallet_transaction(id);
        END IF;
    END$$;

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_constraint
            WHERE conname = 'fk_complain_customer_refund_transaction'
        ) THEN
            ALTER TABLE complain
            ADD CONSTRAINT fk_complain_customer_refund_transaction
            FOREIGN KEY (customer_refund_transaction_id) REFERENCES wallet_transaction(id);
        END IF;
    END$$;

