-- Migration: Remove price negotiation fields from booking table
-- Date: 2025-12-26
-- Purpose:
--  - Xóa các field negotiation vì đã revert về luồng booking bình thường
--  - calculatedPrice, expectedPrice, proposedPrice, finalPrice không còn cần thiết
--  - Hệ thống sẽ tính giá trực tiếp và trừ tiền ngay khi tạo booking

-- ============================================================
-- STEP 1: Drop price negotiation columns
-- ============================================================
ALTER TABLE booking 
DROP COLUMN IF EXISTS calculated_price,
DROP COLUMN IF EXISTS expected_price,
DROP COLUMN IF EXISTS proposed_price,
DROP COLUMN IF EXISTS final_price;

