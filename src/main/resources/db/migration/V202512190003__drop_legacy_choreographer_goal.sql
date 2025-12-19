-- Migration: Drop legacy choreographer_goal table (no longer used)
-- Lưu ý: Bảng này đã được migrate dữ liệu sang booking_goal ở migration V202512190001,
-- nên việc drop sau đó là an toàn.

DO $$
BEGIN
    -- Drop FK on booking.goal_id if it still references choreographer_goal
    IF EXISTS (
        SELECT 1
        FROM information_schema.table_constraints tc
        WHERE tc.table_name = 'booking'
          AND tc.constraint_type = 'FOREIGN KEY'
          AND tc.constraint_name = 'fk_booking_goal_choreographer_goal'
    ) THEN
        ALTER TABLE booking DROP CONSTRAINT fk_booking_goal_choreographer_goal;
    END IF;
END $$;

-- Drop indexes liên quan (nếu còn)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_class c
        JOIN pg_namespace n ON n.oid = c.relnamespace
        WHERE c.relkind = 'i'
          AND c.relname = 'idx_choreographer_goal_choreography_active'
    ) THEN
        DROP INDEX idx_choreographer_goal_choreography_active;
    END IF;
END $$;

-- Cuối cùng, drop bảng choreographer_goal nếu còn tồn tại
DROP TABLE IF EXISTS choreographer_goal;


