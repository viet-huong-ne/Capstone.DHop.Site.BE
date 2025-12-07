-- Migration: Add COMPLAIN_CANCELLED status for user-cancelled complaints
-- This status is used when a user cancels their own complaint (different from DENY which is staff rejection)
-- ===========================

-- Insert COMPLAIN_CANCELLED status if it doesn't exist
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM status 
            WHERE status_type = 'COMPLAIN' 
            AND status_name = 'COMPLAIN CANCELLED'
        ) THEN
            INSERT INTO status (status_type, status_name, description, active, created_at, updated_at)
            VALUES (
                'COMPLAIN',
                'COMPLAIN CANCELLED',
                'Khiếu nại đã được người dùng hủy',
                TRUE,
                NOW(),
                NOW()
            );
        END IF;
    END$$;

