-- Drop legacy event_type usages (FKs, indexes, columns) before removing the table

-- 1) booking: drop FK + indexes, then columns
ALTER TABLE booking DROP CONSTRAINT IF EXISTS fk_booking_event_type;
DROP INDEX IF EXISTS idx_booking_event_type_id;
DROP INDEX IF EXISTS idx_booking_dancer_event_type;
DROP INDEX IF EXISTS idx_booking_event_type;
ALTER TABLE booking DROP COLUMN IF EXISTS event_type_id;
ALTER TABLE booking DROP COLUMN IF EXISTS event_type;

-- 2) job_post: drop index + column
DROP INDEX IF EXISTS idx_job_post_event_type;
ALTER TABLE job_post DROP COLUMN IF EXISTS event_type;

-- 3) drop lookup table
DROP TABLE IF EXISTS event_type;

