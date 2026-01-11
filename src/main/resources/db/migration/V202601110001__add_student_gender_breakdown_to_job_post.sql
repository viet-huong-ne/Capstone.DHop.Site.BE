-- ===========================
-- Migration: Add student gender breakdown fields to job_post
-- Date: 2026-01-11
-- Purpose: Add numberOfMaleStudents and numberOfFemaleStudents to match Booking model
-- This ensures complete student information is captured in Job Post and transferred to Booking
-- ===========================

-- Add number_of_male_students column
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='job_post' AND column_name='number_of_male_students'
    ) THEN
        ALTER TABLE job_post 
        ADD COLUMN number_of_male_students INTEGER DEFAULT 0;
        
        COMMENT ON COLUMN job_post.number_of_male_students IS 'Số lượng học viên nam (cho CHOREOGRAPHER job posts)';
    END IF;
END $$;

-- Add number_of_female_students column
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='job_post' AND column_name='number_of_female_students'
    ) THEN
        ALTER TABLE job_post 
        ADD COLUMN number_of_female_students INTEGER DEFAULT 0;
        
        COMMENT ON COLUMN job_post.number_of_female_students IS 'Số lượng học viên nữ (cho CHOREOGRAPHER job posts)';
    END IF;
END $$;

-- ===========================
-- Validation constraint (optional - for data integrity)
-- ===========================
-- Đảm bảo số học viên nam + nữ không vượt quá tổng số học viên
-- Note: Constraint này có thể skip nếu muốn flexible hơn

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'check_student_count_breakdown'
    ) THEN
        ALTER TABLE job_post
        ADD CONSTRAINT check_student_count_breakdown 
        CHECK (
            (number_of_male_students IS NULL AND number_of_female_students IS NULL)
            OR
            (number_of_students IS NULL)
            OR
            (number_of_male_students + number_of_female_students <= number_of_students)
        );
    END IF;
END $$;

-- ===========================
-- Add index for better query performance
-- ===========================
-- Index for filtering by student gender breakdown
CREATE INDEX IF NOT EXISTS idx_job_post_student_gender_breakdown 
    ON job_post (number_of_male_students, number_of_female_students) 
    WHERE number_of_male_students IS NOT NULL 
       OR number_of_female_students IS NOT NULL;

-- ===========================
-- Data migration (optional)
-- ===========================
-- Nếu có data cũ với studentGender = MALE/FEMALE, có thể auto-fill:
-- MALE → numberOfMaleStudents = numberOfStudents, numberOfFemaleStudents = 0
-- FEMALE → numberOfMaleStudents = 0, numberOfFemaleStudents = numberOfStudents
-- BOTH → Giữ nguyên 0/0 (cần customer update manual)

UPDATE job_post
SET number_of_male_students = number_of_students,
    number_of_female_students = 0
WHERE student_gender = 'MALE' 
  AND number_of_students IS NOT NULL
  AND number_of_male_students = 0;

UPDATE job_post
SET number_of_male_students = 0,
    number_of_female_students = number_of_students
WHERE student_gender = 'FEMALE' 
  AND number_of_students IS NOT NULL
  AND number_of_female_students = 0;

-- BOTH giữ nguyên 0/0 để customer có thể update sau

-- ===========================
-- Comments for documentation
-- ===========================
COMMENT ON TABLE job_post IS 'Bảng lưu thông tin job post (customer tìm provider). Hỗ trợ cả DANCER và CHOREOGRAPHER.';
