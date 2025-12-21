-- Remove session_duration_minutes column from job_post table
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='job_post' AND column_name='session_duration_minutes'
    ) THEN
        ALTER TABLE job_post 
        DROP COLUMN session_duration_minutes;
    END IF;
END $$;

