ALTER TABLE choreographer_experiences
    ALTER COLUMN years TYPE VARCHAR(255)
        USING years::VARCHAR;
ALTER TABLE dancer_experiences
    ALTER COLUMN years TYPE VARCHAR(255)
        USING years::VARCHAR;