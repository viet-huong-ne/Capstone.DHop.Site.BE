-- Migration: Add price negotiation fields to booking table
-- Date: 2025-12-25
-- Purpose:
--  - Thêm các field để hỗ trợ negotiation giá giữa customer và provider
--  - calculatedPrice: Giá sàn tự động tính từ hệ thống
--  - expectedPrice: Giá mong muốn của customer
--  - proposedPrice: Giá đề xuất của provider
--  - finalPrice: Giá cuối cùng sau khi customer chọn

-- ============================================================
-- STEP 1: Add price negotiation columns
-- ============================================================
ALTER TABLE booking 
ADD COLUMN calculated_price DECIMAL(38, 2),
ADD COLUMN expected_price DECIMAL(38, 2),
ADD COLUMN proposed_price DECIMAL(38, 2),
ADD COLUMN final_price DECIMAL(38, 2);

-- ============================================================
-- STEP 2: Comments for documentation
-- ============================================================
COMMENT ON COLUMN booking.calculated_price IS 'Giá sàn tự động tính từ hệ thống (dancer.price × numberOfPeople × durationHours + extra services)';
COMMENT ON COLUMN booking.expected_price IS 'Giá mong muốn của customer (optional)';
COMMENT ON COLUMN booking.proposed_price IS 'Giá đề xuất của provider/dancer (optional)';
COMMENT ON COLUMN booking.final_price IS 'Giá cuối cùng sau khi customer chọn (dùng để thanh toán)';

