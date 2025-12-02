-- ===========================
-- Migration: Add activated_at column to booking table
-- Track when booking status is set to ACTIVATE for 48-hour validation
-- ===========================

-- Add activated_at column (nullable, will be set when status changes to ACTIVATE)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='activated_at'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN activated_at TIMESTAMP(6) WITH TIME ZONE;
    END IF;
END $$;

-- Create index for better query performance (for scheduler to find expired bookings)
CREATE INDEX IF NOT EXISTS idx_booking_activated_at ON booking (activated_at);

-- Create composite index for scheduler queries (status + activated_at)
CREATE INDEX IF NOT EXISTS idx_booking_status_activated_at 
    ON booking (status_id, activated_at) 
    WHERE activated_at IS NOT NULL;

