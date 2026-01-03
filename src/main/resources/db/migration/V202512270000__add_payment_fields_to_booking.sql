-- Migration: Add payment fields to booking table
-- Date: 2025-12-27
-- Purpose:
--  - Thêm các field để hỗ trợ luồng thanh toán mới
--  - suggestedPrice: Giá gợi ý của hệ thống (tự động tính)
--  - customerPrice: Giá customer muốn trả (bắt buộc)
--  - isPaid: Đã thanh toán hay chưa
--  - paidAt: Thời gian thanh toán

-- ============================================================
-- STEP 1: Add payment fields
-- ============================================================
ALTER TABLE booking 
ADD COLUMN suggested_price DECIMAL(38, 2),
ADD COLUMN customer_price DECIMAL(38, 2),
ADD COLUMN is_paid BOOLEAN DEFAULT FALSE,
ADD COLUMN paid_at TIMESTAMP NULL;

-- ============================================================
-- STEP 2: Add comments for documentation
-- ============================================================
COMMENT ON COLUMN booking.suggested_price IS 'Giá gợi ý của hệ thống (tự động tính)';
COMMENT ON COLUMN booking.customer_price IS 'Giá customer muốn trả (bắt buộc)';
COMMENT ON COLUMN booking.is_paid IS 'Đã thanh toán hay chưa';
COMMENT ON COLUMN booking.paid_at IS 'Thời gian thanh toán';

-- ============================================================
-- STEP 3: Update existing bookings
-- ============================================================
-- Đối với các booking cũ, set isPaid = true nếu đã có price và status != PENDING
UPDATE booking 
SET is_paid = TRUE,
    paid_at = booking_date,
    suggested_price = base_price,
    customer_price = price
WHERE price IS NOT NULL 
  AND price > 0
  AND status_id IN (
    SELECT id FROM status 
    WHERE status_name IN ('BOOKING_ACTIVATE', 'BOOKING_COMPLETED', 'BOOKING_ACCEPTED')
  );

-- Đối với các booking PENDING cũ, set suggestedPrice và customerPrice = price nếu có
UPDATE booking 
SET suggested_price = price,
    customer_price = price
WHERE price IS NOT NULL 
  AND price > 0
  AND status_id IN (
    SELECT id FROM status 
    WHERE status_name = 'BOOKING_PENDING'
  )
  AND suggested_price IS NULL;

