ALTER TABLE status
    ADD COLUMN status_type VARCHAR(50) NOT NULL DEFAULT 'UNKNOWN';

ALTER TABLE status
    ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;

-- Unique constraint
ALTER TABLE status
    ADD CONSTRAINT uq_status_type_name UNIQUE (status_type, status_name);

-- Indexes
CREATE INDEX idx_status_type ON status(status_type);

-- Status trung gian để mapping dữ liệu cũ
INSERT INTO status (status_type, status_name, description, active, created_at, updated_at)
VALUES ('UNKNOWN', 'LEGACY', 'Legacy status from old data migration', TRUE, now(), now())
ON CONFLICT DO NOTHING;
