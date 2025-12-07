ALTER TABLE dancer
    DROP COLUMN vector_last_synced_at,
    ADD COLUMN vector_synced BOOLEAN;

ALTER TABLE choreography
    DROP COLUMN vector_last_synced_at,
    ADD COLUMN vector_synced BOOLEAN;
