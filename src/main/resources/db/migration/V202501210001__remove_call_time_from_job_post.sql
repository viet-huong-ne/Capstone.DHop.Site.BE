-- =========================================
-- Migration: Remove call_time from job_post table
-- Description: Xóa column call_time vì không còn sử dụng trong luồng job post DANCER
-- =========================================

-- Drop column call_time from job_post table
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'job_post' AND column_name = 'call_time'
    ) THEN
        ALTER TABLE job_post DROP COLUMN call_time;
    END IF;
END $$;

