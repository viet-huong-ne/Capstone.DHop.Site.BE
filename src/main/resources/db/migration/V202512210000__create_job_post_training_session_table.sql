-- Migration: Create job_post_training_session table to store training sessions for choreographer job posts
-- This allows customers to specify specific training session schedules when creating job posts

CREATE TABLE IF NOT EXISTS job_post_training_session (
    id BIGSERIAL PRIMARY KEY,
    job_post_id BIGINT NOT NULL,
    scheduled_time TIMESTAMP NOT NULL,
    duration_minutes INTEGER NOT NULL,
    session_order INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_job_post_training_session_job_post 
        FOREIGN KEY (job_post_id) 
        REFERENCES job_post(id) 
        ON DELETE CASCADE
);

-- Create index for better query performance
CREATE INDEX IF NOT EXISTS idx_job_post_training_session_job_post 
    ON job_post_training_session(job_post_id);

CREATE INDEX IF NOT EXISTS idx_job_post_training_session_scheduled_time 
    ON job_post_training_session(scheduled_time);

-- Add comments
COMMENT ON TABLE job_post_training_session IS 'Stores training session schedules for choreographer job posts';
COMMENT ON COLUMN job_post_training_session.job_post_id IS 'FK to job_post';
COMMENT ON COLUMN job_post_training_session.scheduled_time IS 'Scheduled time for the training session';
COMMENT ON COLUMN job_post_training_session.duration_minutes IS 'Duration of the training session in minutes';
COMMENT ON COLUMN job_post_training_session.session_order IS 'Order of the session (1, 2, 3, ...)';

