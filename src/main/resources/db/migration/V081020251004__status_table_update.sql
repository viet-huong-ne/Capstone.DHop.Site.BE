-- ===========================
-- Migration script for payment table
-- ===========================

-- 1. Thêm cột status_id nếu chưa tồn tại
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='payment' AND column_name='status_id'
        ) THEN
            ALTER TABLE payment ADD COLUMN status_id BIGINT;
        END IF;
    END$$;

-- 2. Thêm cột user_id nếu chưa tồn tại
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='payment' AND column_name='user_id'
        ) THEN
            ALTER TABLE payment ADD COLUMN user_id BIGINT;
        END IF;
    END$$;

-- 3. Cập nhật dữ liệu mặc định nếu cần (ví dụ: set 0 cho tạm thời)
-- UPDATE payment SET status_id = 0 WHERE status_id IS NULL;
-- UPDATE payment SET user_id = 0 WHERE user_id IS NULL;

-- 4. Set NOT NULL sau khi đã đảm bảo dữ liệu không NULL
ALTER TABLE payment
    ALTER COLUMN status_id SET NOT NULL,
    ALTER COLUMN user_id SET NOT NULL;

-- 5. Tạo index nếu chưa tồn tại
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_class c
                              JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE c.relname = 'idx_payment_order_code' AND c.relkind = 'i'
        ) THEN
            CREATE INDEX idx_payment_order_code ON payment (order_code);
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM pg_class c
                              JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE c.relname = 'idx_payment_user_id' AND c.relkind = 'i'
        ) THEN
            CREATE INDEX idx_payment_user_id ON payment (user_id);
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM pg_class c
                              JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE c.relname = 'idx_payment_status_id' AND c.relkind = 'i'
        ) THEN
            CREATE INDEX idx_payment_status_id ON payment (status_id);
        END IF;
    END$$;

-- 6. Thêm foreign key nếu chưa tồn tại
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.table_constraints
            WHERE table_name='payment' AND constraint_name='fk_payment_status'
        ) THEN
            ALTER TABLE payment
                ADD CONSTRAINT fk_payment_status FOREIGN KEY (status_id) REFERENCES status (id);
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM information_schema.table_constraints
            WHERE table_name='payment' AND constraint_name='fk_payment_user'
        ) THEN
            ALTER TABLE payment
                ADD CONSTRAINT fk_payment_user FOREIGN KEY (user_id) REFERENCES users (id);
        END IF;
    END$$;

-- ===========================
-- Migration script for dancer table
-- ===========================

-- Thêm cột business_license nếu chưa tồn tại
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='dancer' AND column_name='business_license'
        ) THEN
            ALTER TABLE dancer ADD COLUMN business_license VARCHAR(255) DEFAULT '';
        END IF;
    END$$;

-- Set NOT NULL
ALTER TABLE dancer
    ALTER COLUMN business_license SET NOT NULL;
