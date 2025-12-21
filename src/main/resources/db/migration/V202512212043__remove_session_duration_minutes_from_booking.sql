-- Remove session_duration_minutes column from booking table
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='session_duration_minutes'
    ) THEN
        ALTER TABLE booking 
        DROP COLUMN session_duration_minutes;
    END IF;
END $$;

