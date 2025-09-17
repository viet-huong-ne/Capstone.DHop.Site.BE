CREATE TABLE area
(
    id         INT AUTO_INCREMENT NOT NULL,
    created_at datetime           NULL,
    updated_at datetime           NULL,
    city       VARCHAR(100)       NULL,
    district   VARCHAR(100)       NULL,
    status_id  INT                NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE booking
(
    id                          INT AUTO_INCREMENT NOT NULL,
    created_at                  datetime           NULL,
    updated_at                  datetime           NULL,
    address                     VARCHAR(255)       NULL,
    booking_date                datetime           NULL,
    booking_status              VARCHAR(255)       NULL,
    detail                      LONGTEXT           NULL,
    end_time                    datetime           NULL,
    number_of_team_member       INT                NULL,
    number_of_training_sessions INT                NULL,
    price                       DECIMAL(38, 2)     NULL,
    start_time                  datetime           NULL,
    update_booking_date         datetime           NULL,
    area_id                     INT                NOT NULL,
    choreography_id             INT                NULL,
    customer_id                 INT                NOT NULL,
    dancer_id                   INT                NULL,
    status_id                   INT                NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE booking_dance_type
(
    booking_id    INT NOT NULL,
    dance_type_id INT NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (booking_id, dance_type_id)
);

CREATE TABLE booking_feedback
(
    id           INT AUTO_INCREMENT NOT NULL,
    created_at   datetime           NULL,
    updated_at   datetime           NULL,
    comment      VARCHAR(255)       NULL,
    rating       INT                NULL,
    booking_id   INT                NOT NULL,
    from_user_id INT                NOT NULL,
    status_id    INT                NOT NULL,
    to_user_id   INT                NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE choreography
(
    id              INT AUTO_INCREMENT NOT NULL,
    created_at      datetime           NULL,
    updated_at      datetime           NULL,
    about           VARCHAR(255)       NULL,
    price           DECIMAL(10, 2)     NULL,
    year_experience INT                NULL,
    status_id       INT                NOT NULL,
    user_id         INT                NOT NULL,
    bank_account    VARCHAR(255)       NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE choreography_area
(
    choreography_id INT NOT NULL,
    area_id         INT NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (choreography_id, area_id)
);

CREATE TABLE choreography_dance_type
(
    choreography_id INT NOT NULL,
    dance_type_id   INT NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (choreography_id, dance_type_id)
);

CREATE TABLE complain
(
    id                 INT AUTO_INCREMENT NOT NULL,
    created_at         datetime           NULL,
    updated_at         datetime           NULL,
    cancel_person_name VARCHAR(255)       NULL,
    content            VARCHAR(255)       NULL,
    time               datetime           NULL,
    booking_id         INT                NOT NULL,
    previous_status_id INT                NOT NULL,
    status_id          INT                NOT NULL,
    user_id            INT                NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE dance_type
(
    id            INT AUTO_INCREMENT NOT NULL,
    created_at    datetime           NULL,
    updated_at    datetime           NULL,
    `description` VARCHAR(255)       NULL,
    type          VARCHAR(100)       NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE dancer
(
    id               INT AUTO_INCREMENT NOT NULL,
    created_at       datetime           NULL,
    updated_at       datetime           NULL,
    about            LONGTEXT           NULL,
    dancer_nick_name VARCHAR(255)       NULL,
    price            DECIMAL(10, 2)     NULL,
    team_size        INT                NULL,
    year_experience  INT                NULL,
    status_id        INT                NOT NULL,
    user_id          INT                NOT NULL,
    bank_account     VARCHAR(255)       NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE dancer_dance_type
(
    dancer_id     INT NOT NULL,
    dance_type_id INT NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (dancer_id, dance_type_id)
);

CREATE TABLE dancers_area
(
    dancer_id INT NOT NULL,
    area_id   INT NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (dancer_id, area_id)
);

CREATE TABLE payment
(
    id         INT AUTO_INCREMENT NOT NULL,
    created_at datetime           NULL,
    updated_at datetime           NULL,
    amount     INT                NULL,
    order_code BIGINT             NULL,
    status     VARCHAR(255)       NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE performance
(
    id            INT AUTO_INCREMENT NOT NULL,
    created_at    datetime           NULL,
    updated_at    datetime           NULL,
    `description` VARCHAR(255)       NULL,
    media_type    VARCHAR(255)       NULL,
    media_url     VARCHAR(255)       NULL,
    purpose       VARCHAR(255)       NULL,
    booking_id    INT                NULL,
    status_id     INT                NOT NULL,
    user_id       INT                NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE permission
(
    id         INT AUTO_INCREMENT NOT NULL,
    created_at datetime           NULL,
    updated_at datetime           NULL,
    name       VARCHAR(255)       NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE `role`
(
    id         INT AUTO_INCREMENT NOT NULL,
    created_at datetime           NULL,
    updated_at datetime           NULL,
    name       varchar(255)       NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE roles_permissions
(
    role_id       INT NOT NULL,
    permission_id INT NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE status
(
    id            INT AUTO_INCREMENT NOT NULL,
    created_at    datetime           NULL,
    updated_at    datetime           NULL,
    `description` VARCHAR(255)       NULL,
    status_name   VARCHAR(100)       NULL,
    status_type   VARCHAR(255)       NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE subscription
(
    id         INT AUTO_INCREMENT NOT NULL,
    created_at datetime           NULL,
    updated_at datetime           NULL,
    content    VARCHAR(255)       NULL,
    duration   INT                NULL,
    name       VARCHAR(100)       NULL,
    price      DECIMAL(10, 2)     NULL,
    status_id  INT                NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE user_subscription
(
    id              INT AUTO_INCREMENT NOT NULL,
    created_at      datetime           NULL,
    updated_at      datetime           NULL,
    from_date       datetime           NULL,
    to_date         datetime           NULL,
    status_id       INT                NOT NULL,
    subscription_id INT                NOT NULL,
    user_id         INT                NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE users
(
    id         INT AUTO_INCREMENT NOT NULL,
    created_at datetime           NULL,
    updated_at datetime           NULL,
    age        INT                NULL,
    avatar     VARCHAR(255)       NULL,
    email      VARCHAR(255)       NULL,
    name       VARCHAR(255)       NULL,
    password   VARCHAR(255)       NULL,
    phone      VARCHAR(255)       NULL,
    area_id    INT                NULL,
    status_id  INT                NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE users_roles
(
    user_id INT NOT NULL,
    role_id INT NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (user_id, role_id)
);

CREATE TABLE wallet
(
    id         INT AUTO_INCREMENT       NOT NULL,
    created_at datetime                 NULL,
    updated_at datetime                 NULL,
    balance    DECIMAL(15, 2) DEFAULT 0 NULL,
    user_id    INT                      NOT NULL,
    status_id  INT                      NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

CREATE TABLE wallet_transaction
(
    id            INT AUTO_INCREMENT NOT NULL,
    created_at    datetime           NULL,
    updated_at    datetime           NULL,
    amount        DECIMAL(15, 2)     NOT NULL,
    type          VARCHAR(255)       NOT NULL,
    `description` VARCHAR(255)       NULL,
    wallet_id     INT                NOT NULL,
    booking_id    INT                NULL,
    status_id     INT                NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

ALTER TABLE dance_type
    ADD CONSTRAINT UKhppkksjpoea85wr72v11hu6sx UNIQUE (type);

ALTER TABLE booking
    ADD CONSTRAINT FK14d52g8g50ii0a082teb79pil FOREIGN KEY (dancer_id) REFERENCES dancer (id) ON DELETE NO ACTION;

CREATE INDEX FK14d52g8g50ii0a082teb79pil ON booking (dancer_id);

ALTER TABLE area
    ADD CONSTRAINT FK1nsv4iwccm87ae6a5eoqq5xhb FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FK1nsv4iwccm87ae6a5eoqq5xhb ON area (status_id);

ALTER TABLE choreography
    ADD CONSTRAINT FK1sif5lg3t9qriwav50k9u3stc FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FK1sif5lg3t9qriwav50k9u3stc ON choreography (status_id);

ALTER TABLE users_roles
    ADD CONSTRAINT FK2o0jvgh89lemvvo17cbqvdxaa FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE NO ACTION;

ALTER TABLE users
    ADD CONSTRAINT FK3m08uc0bd36m6tgp3g65m20dl FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FK3m08uc0bd36m6tgp3g65m20dl ON users (status_id);

ALTER TABLE choreography_area
    ADD CONSTRAINT FK3xfc07tcw92tmmgfxtx9ime15 FOREIGN KEY (choreography_id) REFERENCES choreography (id) ON DELETE NO ACTION;

ALTER TABLE roles_permissions
    ADD CONSTRAINT FK4hrolwj4ned5i7qe8kyiaak6m FOREIGN KEY (role_id) REFERENCES `role` (id) ON DELETE NO ACTION;

ALTER TABLE complain
    ADD CONSTRAINT FK4uenuxagm7bwwe642wgp5bwse FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FK4uenuxagm7bwwe642wgp5bwse ON complain (status_id);

ALTER TABLE choreography_area
    ADD CONSTRAINT FK6lq6cyc2dv0f719mh4d71ufcc FOREIGN KEY (area_id) REFERENCES area (id) ON DELETE NO ACTION;

CREATE INDEX FK6lq6cyc2dv0f719mh4d71ufcc ON choreography_area (area_id);

ALTER TABLE dancer
    ADD CONSTRAINT FK6semj6ihlmjwa4gvtrfrtbydj FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FK6semj6ihlmjwa4gvtrfrtbydj ON dancer (status_id);

ALTER TABLE dancer_dance_type
    ADD CONSTRAINT FK6xaiar9mxeo6n6blmerpioeo8 FOREIGN KEY (dance_type_id) REFERENCES dance_type (id) ON DELETE NO ACTION;

CREATE INDEX FK6xaiar9mxeo6n6blmerpioeo8 ON dancer_dance_type (dance_type_id);

ALTER TABLE booking_feedback
    ADD CONSTRAINT FK8mgt32ll6olq85dcvuavoms52 FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FK8mgt32ll6olq85dcvuavoms52 ON booking_feedback (status_id);

ALTER TABLE performance
    ADD CONSTRAINT FK8sam0gkv7e7nxo6xpnrcpjulc FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FK8sam0gkv7e7nxo6xpnrcpjulc ON performance (status_id);

ALTER TABLE dancer
    ADD CONSTRAINT FK93a3sfy57ynn0x6i6dwlvyipx FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE NO ACTION;

CREATE INDEX FK93a3sfy57ynn0x6i6dwlvyipx ON dancer (user_id);

ALTER TABLE booking
    ADD CONSTRAINT FK9bfpmfc19q1s22x1hod2y0jtq FOREIGN KEY (choreography_id) REFERENCES choreography (id) ON DELETE NO ACTION;

CREATE INDEX FK9bfpmfc19q1s22x1hod2y0jtq ON booking (choreography_id);

ALTER TABLE wallet
    ADD CONSTRAINT FK_wallet_status FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FK_wallet_status ON wallet (status_id);

ALTER TABLE wallet
    ADD CONSTRAINT FK_wallet_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE NO ACTION;

CREATE INDEX FK_wallet_user ON wallet (user_id);

ALTER TABLE wallet_transaction
    ADD CONSTRAINT FK_wtx_booking FOREIGN KEY (booking_id) REFERENCES booking (id) ON DELETE NO ACTION;

CREATE INDEX FK_wtx_booking ON wallet_transaction (booking_id);

ALTER TABLE wallet_transaction
    ADD CONSTRAINT FK_wtx_status FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FK_wtx_status ON wallet_transaction (status_id);

ALTER TABLE wallet_transaction
    ADD CONSTRAINT FK_wtx_wallet FOREIGN KEY (wallet_id) REFERENCES wallet (id) ON DELETE NO ACTION;

CREATE INDEX FK_wtx_wallet ON wallet_transaction (wallet_id);

ALTER TABLE choreography
    ADD CONSTRAINT FKaro153xw5y8007epxhv2j8d9v FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE NO ACTION;

CREATE INDEX FKaro153xw5y8007epxhv2j8d9v ON choreography (user_id);

ALTER TABLE roles_permissions
    ADD CONSTRAINT FKboeuhl31go7wer3bpy6so7exi FOREIGN KEY (permission_id) REFERENCES permission (id) ON DELETE NO ACTION;

CREATE INDEX FKboeuhl31go7wer3bpy6so7exi ON roles_permissions (permission_id);

ALTER TABLE booking
    ADD CONSTRAINT FKedlrxprmd6gwmvlom5iia9q99 FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FKedlrxprmd6gwmvlom5iia9q99 ON booking (status_id);

ALTER TABLE complain
    ADD CONSTRAINT FKew33kilj1riporu66s01c4wrg FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE NO ACTION;

CREATE INDEX FKew33kilj1riporu66s01c4wrg ON complain (user_id);

ALTER TABLE booking_feedback
    ADD CONSTRAINT FKfhbnbt64x7dd888usetvxo33w FOREIGN KEY (from_user_id) REFERENCES users (id) ON DELETE NO ACTION;

CREATE INDEX FKfhbnbt64x7dd888usetvxo33w ON booking_feedback (from_user_id);

ALTER TABLE subscription
    ADD CONSTRAINT FKfqxlybtdvehorqmb7iqdv8mxy FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FKfqxlybtdvehorqmb7iqdv8mxy ON subscription (status_id);

ALTER TABLE performance
    ADD CONSTRAINT FKgnrih50e9vd2u791msuqhg73a FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE NO ACTION;

CREATE INDEX FKgnrih50e9vd2u791msuqhg73a ON performance (user_id);

ALTER TABLE user_subscription
    ADD CONSTRAINT FKgnxq54b25ymhb76ws4fuw8089 FOREIGN KEY (status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FKgnxq54b25ymhb76ws4fuw8089 ON user_subscription (status_id);

ALTER TABLE booking_dance_type
    ADD CONSTRAINT FKgtq0c85gvuhtw7j2mwld1u646 FOREIGN KEY (booking_id) REFERENCES booking (id) ON DELETE NO ACTION;

ALTER TABLE dancer_dance_type
    ADD CONSTRAINT FKgv3vtfe62374sbqph67hwqp3u FOREIGN KEY (dancer_id) REFERENCES dancer (id) ON DELETE NO ACTION;

ALTER TABLE dancers_area
    ADD CONSTRAINT FKgv7rxr2b6y3e3yuidmlgumam1 FOREIGN KEY (dancer_id) REFERENCES dancer (id) ON DELETE NO ACTION;

ALTER TABLE user_subscription
    ADD CONSTRAINT FKhaqil7thjcrmntsjy8er8akjy FOREIGN KEY (subscription_id) REFERENCES subscription (id) ON DELETE NO ACTION;

CREATE INDEX FKhaqil7thjcrmntsjy8er8akjy ON user_subscription (subscription_id);

ALTER TABLE users
    ADD CONSTRAINT FKiqs16mtikgwpdkjymojji25du FOREIGN KEY (area_id) REFERENCES area (id) ON DELETE NO ACTION;

CREATE INDEX FKiqs16mtikgwpdkjymojji25du ON users (area_id);

ALTER TABLE booking
    ADD CONSTRAINT FKj29bwhn1j6sq9mak0xgjqmuf5 FOREIGN KEY (area_id) REFERENCES area (id) ON DELETE NO ACTION;

CREATE INDEX FKj29bwhn1j6sq9mak0xgjqmuf5 ON booking (area_id);

ALTER TABLE choreography_dance_type
    ADD CONSTRAINT FKk8wyin46geh10pwxvd0wjjhf FOREIGN KEY (choreography_id) REFERENCES choreography (id) ON DELETE NO ACTION;

ALTER TABLE booking_feedback
    ADD CONSTRAINT FKklmfgqxrq5gctybfo1xedywla FOREIGN KEY (booking_id) REFERENCES booking (id) ON DELETE NO ACTION;

CREATE INDEX FKklmfgqxrq5gctybfo1xedywla ON booking_feedback (booking_id);

ALTER TABLE booking
    ADD CONSTRAINT FKkp65eh2qfgadj8yqc8r0xb04w FOREIGN KEY (customer_id) REFERENCES users (id) ON DELETE NO ACTION;

CREATE INDEX FKkp65eh2qfgadj8yqc8r0xb04w ON booking (customer_id);

ALTER TABLE dancers_area
    ADD CONSTRAINT FKmvpdluvbg6j0ajsu9atfo7ee5 FOREIGN KEY (area_id) REFERENCES area (id) ON DELETE NO ACTION;

CREATE INDEX FKmvpdluvbg6j0ajsu9atfo7ee5 ON dancers_area (area_id);

ALTER TABLE complain
    ADD CONSTRAINT FKn4w0amjgi43b0penkxa1d4dk8 FOREIGN KEY (booking_id) REFERENCES booking (id) ON DELETE NO ACTION;

CREATE INDEX FKn4w0amjgi43b0penkxa1d4dk8 ON complain (booking_id);

ALTER TABLE user_subscription
    ADD CONSTRAINT FKn4xrjha3c12vp530y3j0ogef2 FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE NO ACTION;

CREATE INDEX FKn4xrjha3c12vp530y3j0ogef2 ON user_subscription (user_id);

ALTER TABLE choreography_dance_type
    ADD CONSTRAINT FKpejsa9x57j9asqdgs32wv4l4n FOREIGN KEY (dance_type_id) REFERENCES dance_type (id) ON DELETE NO ACTION;

CREATE INDEX FKpejsa9x57j9asqdgs32wv4l4n ON choreography_dance_type (dance_type_id);

ALTER TABLE booking_dance_type
    ADD CONSTRAINT FKq6284mdql3s0bqjywb9bl4wqa FOREIGN KEY (dance_type_id) REFERENCES dance_type (id) ON DELETE NO ACTION;

CREATE INDEX FKq6284mdql3s0bqjywb9bl4wqa ON booking_dance_type (dance_type_id);

ALTER TABLE complain
    ADD CONSTRAINT FKrp98ucs5gmr2jk7tvcajfn1fn FOREIGN KEY (previous_status_id) REFERENCES status (id) ON DELETE NO ACTION;

CREATE INDEX FKrp98ucs5gmr2jk7tvcajfn1fn ON complain (previous_status_id);

ALTER TABLE booking_feedback
    ADD CONSTRAINT FKsa0g8nmxdpskhe132a5wmqhs7 FOREIGN KEY (to_user_id) REFERENCES users (id) ON DELETE NO ACTION;

CREATE INDEX FKsa0g8nmxdpskhe132a5wmqhs7 ON booking_feedback (to_user_id);

ALTER TABLE performance
    ADD CONSTRAINT FKsljp2p0aqekyppeh007md5y0 FOREIGN KEY (booking_id) REFERENCES booking (id) ON DELETE NO ACTION;

CREATE INDEX FKsljp2p0aqekyppeh007md5y0 ON performance (booking_id);

ALTER TABLE users_roles
    ADD CONSTRAINT FKt4v0rrweyk393bdgt107vdx0x FOREIGN KEY (role_id) REFERENCES `role` (id) ON DELETE NO ACTION;

CREATE INDEX FKt4v0rrweyk393bdgt107vdx0x ON users_roles (role_id);