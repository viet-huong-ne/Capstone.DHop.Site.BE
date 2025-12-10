ALTER TABLE dancer
    DROP COLUMN IF EXISTS bank_account_name;

ALTER TABLE dancer
    DROP COLUMN IF EXISTS bank_name;

ALTER TABLE choreography
    DROP COLUMN IF EXISTS bank_account_name;

ALTER TABLE choreography
    DROP COLUMN IF EXISTS bank_name;

