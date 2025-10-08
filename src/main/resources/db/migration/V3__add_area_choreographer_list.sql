CREATE TABLE area_choreographer_list
(
    area_id          BIGINT NOT NULL,
    choreographer_id BIGINT NOT NULL,
    PRIMARY KEY (area_id, choreographer_id),
    CONSTRAINT fk_area FOREIGN KEY (area_id) REFERENCES area (id) ON DELETE CASCADE,
    CONSTRAINT fk_choreographer FOREIGN KEY (choreographer_id) REFERENCES choreography (id) ON DELETE CASCADE
);


CREATE INDEX IF NOT EXISTS idx_city ON area(city);
CREATE INDEX IF NOT EXISTS idx_city_district ON area(city, district);