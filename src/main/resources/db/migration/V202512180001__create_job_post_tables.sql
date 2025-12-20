-- ============================================================
-- Migration: Create Job Post and Job Application tables
-- Description: Luồng đăng việc cho khách hàng (Job Posting flow)
-- ============================================================

-- Table: job_post
-- Bảng lưu thông tin công việc mà khách hàng đăng tuyển
CREATE TABLE IF NOT EXISTS job_post (
    id BIGSERIAL PRIMARY KEY,
    
    -- Basic info
    title VARCHAR(255) NOT NULL,
    description TEXT,
    provider_type VARCHAR(20) NOT NULL, -- DANCER hoặc CHOREOGRAPHER
    expected_price DECIMAL(38, 2) NOT NULL,
    
    -- Schedule fields (cho cả dancer & choreographer)
    event_date DATE,
    start_time TIME,
    end_time TIME,
    number_of_sessions INTEGER,
    session_duration_minutes INTEGER,
    
    -- Location
    area_id BIGINT REFERENCES area(id),
    location_text VARCHAR(500),
    
    -- Status & Metadata
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN', -- OPEN, CLOSED, DELETED_BY_CUSTOMER, EXPIRED
    expires_at TIMESTAMP WITH TIME ZONE,
    posted_by_user_id BIGINT NOT NULL REFERENCES users(id),
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Table: job_application
-- Bảng lưu thông tin ứng tuyển của provider (dancer/choreographer)
CREATE TABLE IF NOT EXISTS job_application (
    id BIGSERIAL PRIMARY KEY,
    
    -- References
    job_post_id BIGINT NOT NULL REFERENCES job_post(id) ON DELETE CASCADE,
    provider_user_id BIGINT NOT NULL REFERENCES users(id),
    
    -- Application content
    cover_note TEXT,
    proposed_price DECIMAL(38, 2), -- Giá đề xuất của ứng viên (có thể null nếu giữ nguyên giá)
    
    -- Status
    status VARCHAR(20) NOT NULL DEFAULT 'APPLIED', -- APPLIED, ACCEPTED, REJECTED, WITHDRAWN
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- Unique constraint: một provider chỉ có thể apply 1 lần cho mỗi job
    UNIQUE (job_post_id, provider_user_id)
);

-- Add proposed_price column if table exists but column doesn't (for existing tables)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.tables 
        WHERE table_name = 'job_application'
    ) AND NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'job_application' AND column_name = 'proposed_price'
    ) THEN
        ALTER TABLE job_application ADD COLUMN proposed_price DECIMAL(38, 2);
    END IF;
END $$;

-- Add job_post_id to booking table (nếu chưa có)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'booking' AND column_name = 'job_post_id'
    ) THEN
        ALTER TABLE booking ADD COLUMN job_post_id BIGINT REFERENCES job_post(id);
    END IF;
END $$;

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_job_post_status ON job_post(status);
CREATE INDEX IF NOT EXISTS idx_job_post_provider_type ON job_post(provider_type);
CREATE INDEX IF NOT EXISTS idx_job_post_posted_by ON job_post(posted_by_user_id);
CREATE INDEX IF NOT EXISTS idx_job_post_area ON job_post(area_id);
CREATE INDEX IF NOT EXISTS idx_job_post_event_date ON job_post(event_date);
CREATE INDEX IF NOT EXISTS idx_job_post_expires_at ON job_post(expires_at);

CREATE INDEX IF NOT EXISTS idx_job_application_job_post ON job_application(job_post_id);
CREATE INDEX IF NOT EXISTS idx_job_application_provider ON job_application(provider_user_id);
CREATE INDEX IF NOT EXISTS idx_job_application_status ON job_application(status);

CREATE INDEX IF NOT EXISTS idx_booking_job_post ON booking(job_post_id);

-- Table comments
COMMENT ON TABLE job_post IS 'Bảng lưu thông tin công việc mà khách hàng đăng tuyển';
COMMENT ON TABLE job_application IS 'Bảng lưu thông tin ứng tuyển của provider (dancer/choreographer)';

-- Column comments (only if columns exist)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'job_post' AND column_name = 'provider_type'
    ) THEN
        COMMENT ON COLUMN job_post.provider_type IS 'Loại provider cần tuyển: DANCER hoặc CHOREOGRAPHER';
    END IF;
    
    IF EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'job_post' AND column_name = 'expected_price'
    ) THEN
        COMMENT ON COLUMN job_post.expected_price IS 'Giá đề xuất của khách hàng';
    END IF;
    
    IF EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'job_application' AND column_name = 'proposed_price'
    ) THEN
        COMMENT ON COLUMN job_application.proposed_price IS 'Giá đề xuất của ứng viên (null = giữ nguyên expected_price)';
    END IF;
END $$;

