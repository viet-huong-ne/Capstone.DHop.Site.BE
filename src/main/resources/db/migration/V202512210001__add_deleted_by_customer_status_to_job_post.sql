-- Migration: Add DELETED_BY_CUSTOMER status to job_post
-- This migration adds a new status DELETED_BY_CUSTOMER to distinguish job post deletion from other cancellations
-- and updates existing CANCELLED status to DELETED_BY_CUSTOMER for clarity

-- Update existing CANCELLED job posts to DELETED_BY_CUSTOMER
-- This makes it clear that these were deleted by customers, not system cancellations
UPDATE job_post 
SET status = 'DELETED_BY_CUSTOMER' 
WHERE status = 'CANCELLED';

-- Add comment to explain the status
COMMENT ON COLUMN job_post.status IS 'Status của job post: OPEN (đang mở), CLOSED (đã đóng), DELETED_BY_CUSTOMER (đã bị khách hàng xóa), EXPIRED (đã hết hạn)';

