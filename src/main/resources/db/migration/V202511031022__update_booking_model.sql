ALTER TABLE booking
    DROP COLUMN booking_status;
ALTER TABLE booking
    ADD COLUMN previous_status_id BIGINT;
ALTER TABLE booking
    ADD CONSTRAINT fk_previous_status_booking
        FOREIGN KEY (previous_status_id) REFERENCES status (id);