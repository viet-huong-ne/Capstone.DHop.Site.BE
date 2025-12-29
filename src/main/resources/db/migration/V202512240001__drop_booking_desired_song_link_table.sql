-- ===========================
-- Migration: Drop booking_desired_song_link table
-- Xóa bảng booking_desired_song_link vì đã thay thế bằng referenceLink trong booking_act_item
-- ===========================

-- Drop foreign key constraint trước
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE table_name = 'booking_desired_song_link'
        AND constraint_name = 'fk_booking_desired_song_link_booking'
    ) THEN
        ALTER TABLE booking_desired_song_link
        DROP CONSTRAINT fk_booking_desired_song_link_booking;
    END IF;
END $$;

-- Drop index nếu có
DROP INDEX IF EXISTS idx_booking_desired_song_link_booking_id;

-- Drop table
DROP TABLE IF EXISTS booking_desired_song_link;

