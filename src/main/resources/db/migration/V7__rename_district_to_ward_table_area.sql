ALTER TABLE area
    RENAME COLUMN district TO ward;

DROP INDEX IF EXISTS idx_city_district;

CREATE INDEX idx_city_ward ON area (city, ward);