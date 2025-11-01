ALTER TABLE booking
    ALTER COLUMN detail TYPE TEXT USING detail::TEXT;

ALTER TABLE booking_transaction
    ALTER COLUMN type TYPE TEXT USING type::TEXT;