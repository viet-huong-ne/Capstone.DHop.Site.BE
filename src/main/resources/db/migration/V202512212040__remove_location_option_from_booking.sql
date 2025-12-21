-- Remove location_option column from booking table
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='location_option'
    ) THEN
        ALTER TABLE booking 
        DROP COLUMN location_option;
    END IF;
END $$;

