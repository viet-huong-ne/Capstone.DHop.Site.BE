-- 1. Tạo table ManyToMany nếu chưa tồn tại
CREATE TABLE IF NOT EXISTS choreographer_dance_type
(
    choreography_id BIGINT NOT NULL,
    dance_type_id   BIGINT NOT NULL,
    PRIMARY KEY (choreography_id, dance_type_id),
    CONSTRAINT fk_cd_choreography FOREIGN KEY (choreography_id) REFERENCES choreography (id),
    CONSTRAINT fk_cd_dance_type FOREIGN KEY (dance_type_id) REFERENCES dance_type (id)
);

-- 2. Tạo index cho table ManyToMany
CREATE INDEX IF NOT EXISTS idx_cd_dance_type_id
    ON choreographer_dance_type (dance_type_id);

-- 3. Thêm cột mới vào table choreography
DO
$$
    BEGIN
        IF NOT EXISTS (SELECT 1
                       FROM information_schema.columns
                       WHERE table_name = 'choreography'
                         AND column_name = 'nick_name') THEN
            ALTER TABLE choreography
                ADD COLUMN nick_name VARCHAR(255);
        END IF;

        IF NOT EXISTS (SELECT 1
                       FROM information_schema.columns
                       WHERE table_name = 'choreography'
                         AND column_name = 'business_license') THEN
            ALTER TABLE choreography
                ADD COLUMN business_license VARCHAR(255);
        END IF;
    END
$$;

-- 4. Tạo index cho cột mới
CREATE INDEX IF NOT EXISTS idx_choreography_nick_name ON choreography (nick_name);
CREATE INDEX IF NOT EXISTS idx_choreography_business_license ON choreography (business_license);
