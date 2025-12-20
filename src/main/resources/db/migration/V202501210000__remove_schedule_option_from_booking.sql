-- ===========================
-- Migration: Remove schedule_option column from booking table
-- Xóa column schedule_option vì không còn sử dụng trong luồng booking mới
-- ===========================

-- Drop column schedule_option from booking table
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'booking' AND column_name = 'schedule_option'
    ) THEN
        ALTER TABLE booking DROP COLUMN schedule_option;
    END IF;
END $$;

-- Drop index if exists for schedule_option
DROP INDEX IF EXISTS idx_booking_schedule_option;

