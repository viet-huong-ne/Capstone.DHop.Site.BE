-- ===========================
-- Migration: Add performance_date column to booking table
-- Store the performance/show date separately for easier querying and display
-- ===========================

-- Add performance_date column (DATE type, nullable for backward compatibility)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='performance_date'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN performance_date DATE;
        
        -- Update existing records: extract date from start_time
        UPDATE booking 
        SET performance_date = DATE(start_time AT TIME ZONE 'Asia/Ho_Chi_Minh')
        WHERE start_time IS NOT NULL AND performance_date IS NULL;
    END IF;
END $$;

-- Create index for better query performance
CREATE INDEX IF NOT EXISTS idx_booking_performance_date ON booking (performance_date);

-- Add comment
COMMENT ON COLUMN booking.performance_date IS 'Ngày diễn ra sự kiện/show (extracted from start_time hoặc từ eventDate/training session đầu tiên)';

