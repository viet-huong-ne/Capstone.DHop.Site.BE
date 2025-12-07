-- Thêm cột status_id (NOT NULL)
ALTER TABLE dance_type
    ADD COLUMN status_id BIGINT NULL;

-- Tạo foreign key constraint
ALTER TABLE dance_type
    ADD CONSTRAINT fk_dance_type_status
        FOREIGN KEY (status_id)
            REFERENCES status(id);
