ALTER TABLE crew_dance_group
    DROP COLUMN dancer_status;
ALTER TABLE crew_dance_group
    ADD COLUMN status_id BIGINT;
ALTER TABLE crew_dance_group
    ADD CONSTRAINT fk_crew_dance_group_status
        FOREIGN KEY (status_id)
            REFERENCES status (id);
ALTER TABLE crew_dance_group
    ADD COLUMN sex boolean;
ALTER TABLE crew_dance_group
    ADD COLUMN description VARCHAR(255);