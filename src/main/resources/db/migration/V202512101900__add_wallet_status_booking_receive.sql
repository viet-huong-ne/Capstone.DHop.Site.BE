-- Migration: add wallet status BOOKING_RECEIVE for payouts to dancer/choreographer
-- Safely inserts if missing

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM status
        WHERE status_type = 'WALLET'
          AND status_name = 'BOOKING_RECEIVE'
    ) THEN
        INSERT INTO status (status_type, status_name, description, active, created_at, updated_at)
        VALUES (
            'WALLET',
            'BOOKING_RECEIVE',
            'Đã nhận tiền booking.',
            TRUE,
            NOW(),
            NOW()
        );
    END IF;
END$$;

