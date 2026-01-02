-- Migration: Create job_post_act_item table to store detailed acts per DANCER job post
-- Date: 2025-12-25
-- Purpose:
--  - Lưu chi tiết từng tiết mục (act) trong một job post của Dancer
--  - Mỗi act gắn với một DanceType, có thời lượng, mô tả, thứ tự diễn

-- ============================================================
-- STEP 1: Create job_post_act_item table
-- ============================================================
CREATE TABLE IF NOT EXISTS job_post_act_item (
    id BIGSERIAL PRIMARY KEY,
    job_post_id BIGINT NOT NULL,
    dance_type_id BIGINT NOT NULL,
    song_name VARCHAR(255) NOT NULL,
    duration_minutes INTEGER NOT NULL,
    description TEXT,
    reference_link VARCHAR(1000),
    order_index INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_job_post_act_item_job_post
        FOREIGN KEY (job_post_id) REFERENCES job_post(id) ON DELETE CASCADE,
    CONSTRAINT fk_job_post_act_item_dance_type
        FOREIGN KEY (dance_type_id) REFERENCES dance_type(id)
);

-- ============================================================
-- STEP 2: Indexes for query performance
-- ============================================================
CREATE INDEX IF NOT EXISTS idx_job_post_act_item_job_post_id
    ON job_post_act_item(job_post_id);

CREATE INDEX IF NOT EXISTS idx_job_post_act_item_dance_type_id
    ON job_post_act_item(dance_type_id);

CREATE INDEX IF NOT EXISTS idx_job_post_act_item_order_index
    ON job_post_act_item(job_post_id, order_index);

-- ============================================================
-- STEP 3: Comments for documentation
-- ============================================================
COMMENT ON TABLE job_post_act_item IS 'Chi tiết các tiết mục (acts) của mỗi job post DANCER.';
COMMENT ON COLUMN job_post_act_item.job_post_id IS 'FK tới bảng job_post';
COMMENT ON COLUMN job_post_act_item.dance_type_id IS 'FK tới bảng dance_type (thể loại nhảy của act)';
COMMENT ON COLUMN job_post_act_item.song_name IS 'Tên bài hát / tiết mục';
COMMENT ON COLUMN job_post_act_item.duration_minutes IS 'Thời lượng tiết mục (phút)';
COMMENT ON COLUMN job_post_act_item.reference_link IS 'Link video mẫu / tham khảo phong cách nhảy';
COMMENT ON COLUMN job_post_act_item.order_index IS 'Thứ tự diễn trong chương trình (1 = mở màn, 2 = tiếp theo, ...)';

