-- =========================================
-- Migration: Add dance_types to job_post (Many-to-Many relationship)
-- Description: Tạo join table để lưu nhiều thể loại nhảy cho cả DANCER và CHOREOGRAPHER job post
-- =========================================

-- Drop old column if exists (from previous migration attempt)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'job_post' AND column_name = 'dance_type_id'
    ) THEN
        ALTER TABLE job_post DROP CONSTRAINT IF EXISTS fk_job_post_dance_type;
        ALTER TABLE job_post DROP COLUMN dance_type_id;
    END IF;
END $$;

-- Create join table for Many-to-Many relationship
CREATE TABLE IF NOT EXISTS job_post_dance_type (
    job_post_id BIGINT NOT NULL,
    dance_type_id BIGINT NOT NULL,
    PRIMARY KEY (job_post_id, dance_type_id),
    CONSTRAINT fk_job_post_dance_type_job_post 
        FOREIGN KEY (job_post_id) REFERENCES job_post(id) ON DELETE CASCADE,
    CONSTRAINT fk_job_post_dance_type_dance_type 
        FOREIGN KEY (dance_type_id) REFERENCES dance_type(id) ON DELETE CASCADE
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_job_post_dance_type_job_post_id 
ON job_post_dance_type(job_post_id);

CREATE INDEX IF NOT EXISTS idx_job_post_dance_type_dance_type_id 
ON job_post_dance_type(dance_type_id);

-- Add comment
COMMENT ON TABLE job_post_dance_type IS 'Join table: Nhiều thể loại nhảy cho cả DANCER và CHOREOGRAPHER job post';
COMMENT ON COLUMN job_post_dance_type.job_post_id IS 'FK to job_post';
COMMENT ON COLUMN job_post_dance_type.dance_type_id IS 'FK to dance_type';

