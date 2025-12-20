-- =========================================
-- Migration: Remove dance_genre, add danceTypes (Many-to-Many) for Booking
-- Description: 
--   1. Xóa column dance_genre từ job_post và booking
--   2. Tạo join table booking_dance_type để lưu nhiều thể loại nhảy cho Booking
-- =========================================

-- ===== Remove dance_genre from job_post =====
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'job_post' AND column_name = 'dance_genre'
    ) THEN
        ALTER TABLE job_post DROP COLUMN dance_genre;
    END IF;
END $$;

-- ===== Remove dance_genre from booking =====
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'booking' AND column_name = 'dance_genre'
    ) THEN
        ALTER TABLE booking DROP COLUMN dance_genre;
    END IF;
END $$;

-- ===== Create join table for Booking and DanceType (Many-to-Many) =====
CREATE TABLE IF NOT EXISTS booking_dance_type (
    booking_id BIGINT NOT NULL,
    dance_type_id BIGINT NOT NULL,
    PRIMARY KEY (booking_id, dance_type_id),
    CONSTRAINT fk_booking_dance_type_booking 
        FOREIGN KEY (booking_id) REFERENCES booking(id) ON DELETE CASCADE,
    CONSTRAINT fk_booking_dance_type_dance_type 
        FOREIGN KEY (dance_type_id) REFERENCES dance_type(id) ON DELETE CASCADE
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_booking_dance_type_booking_id 
ON booking_dance_type(booking_id);

CREATE INDEX IF NOT EXISTS idx_booking_dance_type_dance_type_id 
ON booking_dance_type(dance_type_id);

-- Add comments
COMMENT ON TABLE booking_dance_type IS 'Join table: Nhiều thể loại nhảy cho Booking (dùng chung cho cả DANCER và CHOREOGRAPHER)';
COMMENT ON COLUMN booking_dance_type.booking_id IS 'FK to booking';
COMMENT ON COLUMN booking_dance_type.dance_type_id IS 'FK to dance_type';

