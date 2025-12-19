-- Migration: Add detailed fields to job_post for DANCER and CHOREOGRAPHER bookings
-- This ensures job posts have all necessary information to create complete bookings

-- ===== Add DANCER-specific fields =====
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS event_type VARCHAR(50);
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS reference_link VARCHAR(500);
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS dance_genre VARCHAR(100);
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS specific_song VARCHAR(255);
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS performance_duration_minutes INTEGER;
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS booking_type VARCHAR(50);
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS call_time TIMESTAMP WITH TIME ZONE;
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS number_of_people INTEGER;

-- ===== Add CHOREOGRAPHER-specific fields =====
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS goal_id BIGINT;
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS schedule_type VARCHAR(50);
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS number_of_students INTEGER;
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS average_age INTEGER;
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS current_level VARCHAR(100);
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS student_gender VARCHAR(20);
ALTER TABLE job_post ADD COLUMN IF NOT EXISTS location_type VARCHAR(50);

-- ===== Add FK constraint for goal =====
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_job_post_goal'
    ) THEN
        ALTER TABLE job_post 
        ADD CONSTRAINT fk_job_post_goal 
        FOREIGN KEY (goal_id) REFERENCES booking_goal(id);
    END IF;
END $$;

-- ===== Create desired song links table for job posts =====
CREATE TABLE IF NOT EXISTS job_post_desired_song_link (
    id BIGSERIAL PRIMARY KEY,
    job_post_id BIGINT NOT NULL,
    song_link VARCHAR(500) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_job_post_desired_song_link_job_post 
        FOREIGN KEY (job_post_id) REFERENCES job_post(id) ON DELETE CASCADE
);

-- ===== Create indexes =====
CREATE INDEX IF NOT EXISTS idx_job_post_desired_song_link_job_post_id 
ON job_post_desired_song_link(job_post_id);

CREATE INDEX IF NOT EXISTS idx_job_post_goal_id 
ON job_post(goal_id);

CREATE INDEX IF NOT EXISTS idx_job_post_event_type 
ON job_post(event_type);

CREATE INDEX IF NOT EXISTS idx_job_post_booking_type 
ON job_post(booking_type);

-- ===== Add comments =====
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'job_post' AND column_name = 'event_type'
    ) THEN
        COMMENT ON COLUMN job_post.event_type IS 'Loại sự kiện cho DANCER (VD: WEDDING_PERFORMANCE, BATTLE_COMPETITION)';
        COMMENT ON COLUMN job_post.reference_link IS 'Link tham khảo cho phong cách nhảy';
        COMMENT ON COLUMN job_post.dance_genre IS 'Thể loại nhảy (Hip-hop, K-pop, Jazz...)';
        COMMENT ON COLUMN job_post.specific_song IS 'Bài hát cụ thể muốn nhảy';
        COMMENT ON COLUMN job_post.performance_duration_minutes IS 'Thời lượng biểu diễn (phút)';
        COMMENT ON COLUMN job_post.booking_type IS 'Tính chất booking (STANDARD_BOOKING, URGENT_BOOKING)';
        COMMENT ON COLUMN job_post.call_time IS 'Giờ có mặt trước giờ diễn';
        COMMENT ON COLUMN job_post.number_of_people IS 'Số lượng thành viên nhóm nhảy cần thuê';
    END IF;
    
    IF EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'job_post' AND column_name = 'goal_id'
    ) THEN
        COMMENT ON COLUMN job_post.goal_id IS 'FK to booking_goal - Mục tiêu của booking cho CHOREOGRAPHER';
        COMMENT ON COLUMN job_post.schedule_type IS 'Loại lịch trình (FLEXIBLE, FIXED...)';
        COMMENT ON COLUMN job_post.number_of_students IS 'Số lượng học viên';
        COMMENT ON COLUMN job_post.average_age IS 'Độ tuổi trung bình của học viên';
        COMMENT ON COLUMN job_post.current_level IS 'Trình độ hiện tại (BEGINNER, INTERMEDIATE, ADVANCED)';
        COMMENT ON COLUMN job_post.student_gender IS 'Giới tính học viên (MALE, FEMALE, MIXED)';
        COMMENT ON COLUMN job_post.location_type IS 'Loại địa điểm (STUDIO, SCHOOL, HOME...)';
    END IF;
END $$;

COMMENT ON TABLE job_post_desired_song_link IS 'Bảng lưu các link bài hát mong muốn cho job post (array)';
COMMENT ON COLUMN job_post_desired_song_link.song_link IS 'URL của bài hát/video tham khảo';

