ALTER TABLE performance
    DROP COLUMN media_type;
ALTER TABLE performance
    DROP COLUMN media_url;
ALTER TABLE performance
    DROP COLUMN user_id;
ALTER TABLE performance
    DROP CONSTRAINT IF EXISTS fkgnrih50e9vd2u791msuqhg73a;


ALTER TABLE performance
    ADD COLUMN dancer_id BIGINT;
ALTER TABLE performance
    ADD CONSTRAINT fk_performance_dancer
        FOREIGN KEY (dancer_id)
            REFERENCES dancer (id) ON DELETE CASCADE;


ALTER TABLE performance
    ADD COLUMN choreographer_id BIGINT;
ALTER TABLE performance
    ADD CONSTRAINT fk_performance_choreographer
        FOREIGN KEY (choreographer_Id)
            REFERENCES choreography (id) ON DELETE CASCADE;

CREATE TABLE IF NOT EXISTS performance_videos
(
    performance_id BIGINT       NOT NULL,
    video_url      VARCHAR(255) NOT NULL,
    PRIMARY KEY (performance_id, video_url),
    CONSTRAINT fk_performance_videos_performance
        FOREIGN KEY (performance_id)
            REFERENCES performance (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS performance_images
(
    performance_id BIGINT       NOT NULL,
    image_url      VARCHAR(255) NOT NULL,
    PRIMARY KEY (performance_id, image_url),
    CONSTRAINT fk_performance_images_performance
        FOREIGN KEY (performance_id)
            REFERENCES performance (id) ON DELETE CASCADE
);