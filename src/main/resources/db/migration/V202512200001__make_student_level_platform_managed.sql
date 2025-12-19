-- =========================================
-- Make student_level platform-managed
-- - Drop choreography_id (provider-managed)
-- - Add unique name
-- - Seed default levels
-- - Add student_level_id to job_post
-- =========================================

-- Drop FK to choreography if exists
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE table_name = 'student_level' AND constraint_name = 'fk_student_level_choreography'
    ) THEN
        ALTER TABLE student_level DROP CONSTRAINT fk_student_level_choreography;
    END IF;
END $$;

-- Drop old index that depended on choreography_id
DROP INDEX IF EXISTS idx_student_level_choreography_active;

-- Drop provider-owned column
ALTER TABLE student_level DROP COLUMN IF EXISTS choreography_id;

-- Ensure unique name to avoid duplicates across platform
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE table_name = 'student_level' AND constraint_type = 'UNIQUE' AND constraint_name = 'uq_student_level_name'
    ) THEN
        ALTER TABLE student_level ADD CONSTRAINT uq_student_level_name UNIQUE (name);
    END IF;
END $$;

-- Ensure default active flag
ALTER TABLE student_level ALTER COLUMN is_active SET DEFAULT TRUE;

-- Seed common student levels (idempotent)
INSERT INTO student_level (name, description, is_active)
VALUES
    ('BEGINNER', 'Học viên chưa biết gì', TRUE),
    ('BASIC', 'Đã nắm một số động tác cơ bản', TRUE),
    ('INTERMEDIATE', 'Trình độ trung bình, đã có kinh nghiệm', TRUE),
    ('ADVANCED', 'Trình độ cao, có thể biểu diễn/thi đấu', TRUE),
    ('PROFESSIONAL', 'Chuyên nghiệp, nhiều kinh nghiệm sân khấu', TRUE)
ON CONFLICT (name) DO NOTHING;

-- Add student_level_id to job_post for choreographer jobs
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'job_post' AND column_name = 'student_level_id'
    ) THEN
        ALTER TABLE job_post
            ADD COLUMN student_level_id BIGINT,
            ADD CONSTRAINT fk_job_post_student_level FOREIGN KEY (student_level_id) REFERENCES student_level(id);
        COMMENT ON COLUMN job_post.student_level_id IS 'ID trình độ học viên (platform-managed lookup)';
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_job_post_student_level_id
    ON job_post (student_level_id)
    WHERE student_level_id IS NOT NULL;

