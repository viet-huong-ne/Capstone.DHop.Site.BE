-- ===========================
-- Migration: Remove specific_song column from booking table
-- Xóa column specific_song vì đã thay thế bằng actItems (booking_act_item table)
-- ===========================

DO $$
BEGIN
    -- Drop column specific_song từ bảng booking
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='specific_song'
    ) THEN
        ALTER TABLE booking 
        DROP COLUMN specific_song;
    END IF;
END $$;

