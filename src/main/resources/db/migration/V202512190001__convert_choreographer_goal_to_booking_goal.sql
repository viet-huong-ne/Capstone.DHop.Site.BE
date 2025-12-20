-- ============================================================
-- Migration: Convert ChoreographerGoal to platform-managed BookingGoal
-- Description: Chuyển ChoreographerGoal từ user-managed sang platform-managed lookup table
-- ============================================================

-- ============================================================
-- 1. CREATE TABLE booking_goal (lookup table do nền tảng quản lý)
-- ============================================================
CREATE TABLE IF NOT EXISTS booking_goal (
    id BIGSERIAL PRIMARY KEY,
    created_at TIMESTAMP(6) WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6) WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    provider_type VARCHAR(20) NOT NULL, -- DANCER hoặc CHOREOGRAPHER
    is_active BOOLEAN DEFAULT TRUE
);

COMMENT ON TABLE booking_goal IS 'Bảng lưu các mục tiêu booking (CRUD bởi nền tảng - STAFF/ADMIN)';
COMMENT ON COLUMN booking_goal.name IS 'Tên mục tiêu (ví dụ: Tiệc cưới, Nhảy đối kháng, Dựng bài cho sự kiện)';
COMMENT ON COLUMN booking_goal.description IS 'Mô tả mục tiêu';
COMMENT ON COLUMN booking_goal.provider_type IS 'Loại provider: DANCER hoặc CHOREOGRAPHER';
COMMENT ON COLUMN booking_goal.is_active IS 'Trạng thái active';

-- Indexes
CREATE INDEX IF NOT EXISTS idx_booking_goal_provider_type ON booking_goal(provider_type, is_active);
CREATE INDEX IF NOT EXISTS idx_booking_goal_active ON booking_goal(is_active);

-- ============================================================
-- 2. INSERT DEFAULT GOALS
-- ============================================================

-- Insert default goals cho CHOREOGRAPHER
INSERT INTO booking_goal (name, description, provider_type, is_active) VALUES
    ('EVENT_CHOREOGRAPHY', 'Dựng bài cho sự kiện (Khai trương, Đám cưới, Year End Party...)', 'CHOREOGRAPHER', TRUE),
    ('BASIC_ADVANCED_LEARNING', 'Học nhảy cơ bản/nâng cao', 'CHOREOGRAPHER', TRUE),
    ('COMPETITION_TRAINING', 'Luyện tập cho cuộc thi', 'CHOREOGRAPHER', TRUE),
    ('MV_CHOREOGRAPHY', 'Dựng bài cho MV/Video', 'CHOREOGRAPHER', TRUE),
    ('WEDDING_CHOREOGRAPHY', 'Dựng bài cho tiệc cưới', 'CHOREOGRAPHER', TRUE),
    ('PERFORMANCE_PREPARATION', 'Chuẩn bị biểu diễn', 'CHOREOGRAPHER', TRUE)
ON CONFLICT (name) DO NOTHING;

-- Insert default goals cho DANCER
INSERT INTO booking_goal (name, description, provider_type, is_active) VALUES
    ('WEDDING_PERFORMANCE', 'Biểu diễn tại tiệc cưới', 'DANCER', TRUE),
    ('BATTLE_COMPETITION', 'Nhảy đối kháng / Thi đấu', 'DANCER', TRUE),
    ('EVENT_PERFORMANCE', 'Biểu diễn sự kiện (Khai trương, Year End Party...)', 'DANCER', TRUE),
    ('MV_VIDEO', 'Quay MV / Video', 'DANCER', TRUE),
    ('BACKUP_DANCER', 'Nhảy phụ họa cho ca sĩ', 'DANCER', TRUE),
    ('INTERACTIVE_DANCE', 'Hoạt náo / Giao lưu tại club/bar', 'DANCER', TRUE)
ON CONFLICT (name) DO NOTHING;

-- ============================================================
-- 3. MIGRATE DATA từ choreographer_goal sang booking_goal
-- ============================================================
-- Migrate dữ liệu từ choreographer_goal cũ (nếu có)
-- Chỉ migrate các goals unique, tránh duplicate
INSERT INTO booking_goal (name, description, provider_type, is_active)
SELECT DISTINCT ON (cg.name) 
    cg.name,
    COALESCE(cg.description, '') as description,
    'CHOREOGRAPHER' as provider_type,
    COALESCE(cg.is_active, TRUE) as is_active
FROM choreographer_goal cg
WHERE NOT EXISTS (
    SELECT 1 FROM booking_goal bg WHERE bg.name = cg.name
)
ON CONFLICT (name) DO NOTHING;

-- ============================================================
-- 4. UPDATE BOOKING TABLE - Thay đổi FK từ choreographer_goal sang booking_goal
-- ============================================================

-- Bước 1: Tạo mapping table tạm để map goal_id cũ sang mới
CREATE TEMP TABLE goal_mapping AS
SELECT 
    cg.id as old_goal_id,
    bg.id as new_goal_id
FROM choreographer_goal cg
LEFT JOIN booking_goal bg ON bg.name = cg.name AND bg.provider_type = 'CHOREOGRAPHER';

-- Bước 2: Cập nhật booking.goal_id sang booking_goal mới
UPDATE booking b
SET goal_id = gm.new_goal_id
FROM goal_mapping gm
WHERE b.goal_id = gm.old_goal_id
AND gm.new_goal_id IS NOT NULL;

-- Bước 3: Drop constraint cũ và tạo constraint mới
ALTER TABLE booking 
    DROP CONSTRAINT IF EXISTS fk_booking_goal;

ALTER TABLE booking 
    ADD CONSTRAINT fk_booking_goal 
    FOREIGN KEY (goal_id) REFERENCES booking_goal(id);

-- Drop temp table
DROP TABLE IF EXISTS goal_mapping;

-- ============================================================
-- 5. UPDATE INDEXES
-- ============================================================
-- Index đã được tạo ở trên, nhưng đảm bảo index cho booking.goal_id
CREATE INDEX IF NOT EXISTS idx_booking_goal_id 
    ON booking (goal_id) 
    WHERE goal_id IS NOT NULL;

