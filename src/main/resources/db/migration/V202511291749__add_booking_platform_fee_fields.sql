-- ===========================
-- Migration: Add platform fee fields to booking table
-- base_price: Base price before platform fee
-- platform_fee: Platform fee (20% of base price)
-- ===========================

-- 1. Add base_price column
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='booking' AND column_name='base_price'
        ) THEN
            ALTER TABLE booking ADD COLUMN base_price DECIMAL(38, 2);
        END IF;
    END$$;

-- 2. Add platform_fee column
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name='booking' AND column_name='platform_fee'
        ) THEN
            ALTER TABLE booking ADD COLUMN platform_fee DECIMAL(38, 2);
        END IF;
    END$$;

-- 3. Backfill existing data: Set base_price = price, platform_fee = price * 0.20
-- (Assuming existing bookings already include platform fee in price)
DO $$
    BEGIN
        UPDATE booking
        SET base_price = price / 1.20,
            platform_fee = price * 0.20 / 1.20
        WHERE base_price IS NULL AND price IS NOT NULL;
    END$$;

-- 4. Create indexes for better query performance
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_class c
            JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE c.relname = 'idx_booking_base_price' AND c.relkind = 'i'
        ) THEN
            CREATE INDEX idx_booking_base_price ON booking (base_price);
        END IF;
    END$$;

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_class c
            JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE c.relname = 'idx_booking_platform_fee' AND c.relkind = 'i'
        ) THEN
            CREATE INDEX idx_booking_platform_fee ON booking (platform_fee);
        END IF;
    END$$;

