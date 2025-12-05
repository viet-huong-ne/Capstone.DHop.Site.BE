-- ===========================
-- Migration: Add user_subscription_id to complain table
-- Support complain for subscription and general system issues
-- ===========================

-- 1. Make booking_id nullable (for subscription/general complains)
DO $$
    BEGIN
        IF EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='booking_id' 
            AND is_nullable = 'NO'
        ) THEN
            ALTER TABLE complain ALTER COLUMN booking_id DROP NOT NULL;
        END IF;
    END$$;

-- 2. Make previous_status_id nullable (not needed for subscription/general complains)
DO $$
    BEGIN
        IF EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='previous_status_id' 
            AND is_nullable = 'NO'
        ) THEN
            ALTER TABLE complain ALTER COLUMN previous_status_id DROP NOT NULL;
        END IF;
    END$$;

-- 3. Add user_subscription_id column
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='complain' AND column_name='user_subscription_id'
        ) THEN
            ALTER TABLE complain ADD COLUMN user_subscription_id BIGINT;
        END IF;
    END$$;

-- 4. Add foreign key constraint for user_subscription_id
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_constraint
            WHERE conname = 'fk_complain_user_subscription'
        ) THEN
            ALTER TABLE complain
            ADD CONSTRAINT fk_complain_user_subscription
            FOREIGN KEY (user_subscription_id) REFERENCES user_subscription(id);
        END IF;
    END$$;

-- 5. Create index for user_subscription_id for better query performance
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_class c
            JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE c.relname = 'idx_complain_user_subscription_id' AND c.relkind = 'i'
        ) THEN
            CREATE INDEX idx_complain_user_subscription_id ON complain (user_subscription_id);
        END IF;
    END$$;

