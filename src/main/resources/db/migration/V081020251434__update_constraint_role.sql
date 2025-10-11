ALTER TABLE role
    DROP CONSTRAINT IF EXISTS role_name_check;

ALTER TABLE role
    ADD CONSTRAINT role_name_check
        CHECK (name IN ('ADMIN', 'USER', 'DANCER', 'CHOREOGRAPHY', 'STAFF'));
