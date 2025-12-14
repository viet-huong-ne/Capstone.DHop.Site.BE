-- ===========================
-- Migration: Add new booking form fields
-- Thêm các field mới cho form booking Nhóm nhảy và Biên đạo
-- ===========================

-- ===========================
-- 1. FIELDS FOR NHÓM NHẢY (Dancer Booking)
-- ===========================

-- Add event_type (Loại hình sự kiện)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='event_type'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN event_type VARCHAR(50);
        COMMENT ON COLUMN booking.event_type IS 'Loại hình sự kiện: EVENT_PERFORMANCE, MV_VIDEO, BACKUP_DANCER, INTERACTIVE_DANCE, BATTLE_COMPETITION';
    END IF;
END $$;

-- Add reference_link (Link tham khảo)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='reference_link'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN reference_link TEXT;
        COMMENT ON COLUMN booking.reference_link IS 'Link tham khảo cho phong cách nhảy';
    END IF;
END $$;

-- Add dance_genre (Thể loại nhảy)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='dance_genre'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN dance_genre VARCHAR(100);
        COMMENT ON COLUMN booking.dance_genre IS 'Thể loại nhảy (Hip-hop, K-pop, Jazz, etc.)';
    END IF;
END $$;

-- Add specific_song (Bài hát cụ thể)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='specific_song'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN specific_song VARCHAR(255);
        COMMENT ON COLUMN booking.specific_song IS 'Bài hát cụ thể muốn nhảy';
    END IF;
END $$;

-- Add performance_duration_minutes (Thời lượng diễn)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='performance_duration_minutes'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN performance_duration_minutes INTEGER;
        COMMENT ON COLUMN booking.performance_duration_minutes IS 'Thời lượng diễn tính bằng phút (ví dụ: 30)';
    END IF;
END $$;

-- Add booking_type (Tính chất Booking)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='booking_type'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN booking_type VARCHAR(50);
        COMMENT ON COLUMN booking.booking_type IS 'Tính chất booking: STANDARD_BOOKING (đặt trước >24h), URGENT_BOOKING';
    END IF;
END $$;

-- Add call_time (Giờ có mặt)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='call_time'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN call_time TIMESTAMP(6) WITH TIME ZONE;
        COMMENT ON COLUMN booking.call_time IS 'Giờ có mặt (Call Time) trước giờ diễn';
    END IF;
END $$;

-- ===========================
-- 2. FIELDS FOR BIÊN ĐẠO (Choreographer Booking)
-- ===========================

-- Add choreography_goal (Mục tiêu)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='choreography_goal'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN choreography_goal VARCHAR(50);
        COMMENT ON COLUMN booking.choreography_goal IS 'Mục tiêu: EVENT_CHOREOGRAPHY, BASIC_ADVANCED_LEARNING, COMPETITION_TRAINING, MV_CHOREOGRAPHY';
    END IF;
END $$;

-- Add session_duration_minutes (Thời lượng mỗi buổi)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='session_duration_minutes'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN session_duration_minutes INTEGER;
        COMMENT ON COLUMN booking.session_duration_minutes IS 'Thời lượng mỗi buổi tập: 60, 90, hoặc 120 phút';
    END IF;
END $$;

-- Add schedule_type (Loại lịch học)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='schedule_type'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN schedule_type VARCHAR(50);
        COMMENT ON COLUMN booking.schedule_type IS 'Loại lịch học: FLEXIBLE_SCHEDULE (linh hoạt 1 tuần), URGENT_BOOKING';
    END IF;
END $$;

-- Add number_of_students (Số lượng học viên)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='number_of_students'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN number_of_students INTEGER;
        COMMENT ON COLUMN booking.number_of_students IS 'Số lượng học viên';
    END IF;
END $$;

-- Add average_age (Độ tuổi trung bình)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='average_age'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN average_age INTEGER;
        COMMENT ON COLUMN booking.average_age IS 'Độ tuổi trung bình của các học viên';
    END IF;
END $$;

-- Add current_level (Trình độ hiện tại)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='current_level'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN current_level VARCHAR(50);
        COMMENT ON COLUMN booking.current_level IS 'Trình độ: BEGINNER (chưa biết gì), BASIC (cơ bản), ADVANCED (nâng cao)';
    END IF;
END $$;

-- Add student_gender (Giới tính)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='student_gender'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN student_gender VARCHAR(20);
        COMMENT ON COLUMN booking.student_gender IS 'Giới tính: MALE, FEMALE, BOTH';
    END IF;
END $$;

-- Add location_type (Loại địa điểm)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='booking' AND column_name='location_type'
    ) THEN
        ALTER TABLE booking 
        ADD COLUMN location_type VARCHAR(50);
        COMMENT ON COLUMN booking.location_type IS 'Loại địa điểm: SELF_PROVIDED (tự ghi), CHOREOGRAPHER_RENT (nhờ biên đạo thuê)';
    END IF;
END $$;

-- ===========================
-- 3. CREATE TABLE FOR DESIRED SONG LINKS (Multiple links)
-- ===========================

-- Create booking_desired_song_link table for storing multiple song links
CREATE TABLE IF NOT EXISTS booking_desired_song_link
(
    id         BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    created_at TIMESTAMP(6) WITH TIME ZONE,
    updated_at TIMESTAMP(6) WITH TIME ZONE,
    booking_id BIGINT NOT NULL,
    song_link  TEXT NOT NULL,
    CONSTRAINT fk_booking_desired_song_link_booking
        FOREIGN KEY (booking_id) REFERENCES booking (id) ON DELETE CASCADE
);

-- Add comment
COMMENT ON TABLE booking_desired_song_link IS 'Bảng lưu các link bài hát mong muốn cho booking biên đạo (có thể nhiều link)';
COMMENT ON COLUMN booking_desired_song_link.booking_id IS 'ID của booking';
COMMENT ON COLUMN booking_desired_song_link.song_link IS 'Link bài hát tham khảo';

-- Create index for better query performance
CREATE INDEX IF NOT EXISTS idx_booking_desired_song_link_booking_id 
    ON booking_desired_song_link (booking_id);

-- ===========================
-- 4. CREATE INDEXES FOR NEW FIELDS
-- ===========================

-- Index for event_type (for filtering by event type)
CREATE INDEX IF NOT EXISTS idx_booking_event_type 
    ON booking (event_type) 
    WHERE event_type IS NOT NULL;

-- Index for booking_type (for filtering by booking type)
CREATE INDEX IF NOT EXISTS idx_booking_booking_type 
    ON booking (booking_type) 
    WHERE booking_type IS NOT NULL;

-- Index for choreography_goal (for filtering by goal)
CREATE INDEX IF NOT EXISTS idx_booking_choreography_goal 
    ON booking (choreography_goal) 
    WHERE choreography_goal IS NOT NULL;

-- Index for call_time (for querying by call time)
CREATE INDEX IF NOT EXISTS idx_booking_call_time 
    ON booking (call_time) 
    WHERE call_time IS NOT NULL;

-- Composite index for dancer bookings (dancer_id + event_type)
CREATE INDEX IF NOT EXISTS idx_booking_dancer_event_type 
    ON booking (dancer_id, event_type) 
    WHERE dancer_id IS NOT NULL AND event_type IS NOT NULL;

-- Composite index for choreographer bookings (choreography_id + choreography_goal)
CREATE INDEX IF NOT EXISTS idx_booking_choreography_id_goal 
    ON booking (choreography_id, choreography_goal) 
    WHERE choreography_id IS NOT NULL AND choreography_goal IS NOT NULL;

