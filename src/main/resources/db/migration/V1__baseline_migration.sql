CREATE TABLE `area`
(
    `id`         bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at` datetime(6)  DEFAULT null,
    `updated_at` datetime(6)  DEFAULT null,
    `city`       varchar(100) DEFAULT null,
    `district`   varchar(100) DEFAULT null,
    `status_id`  bigint             NOT NULL
);

CREATE TABLE `booking`
(
    `id`                          bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`                  datetime(6)    DEFAULT null,
    `updated_at`                  datetime(6)    DEFAULT null,
    `address`                     varchar(255)   DEFAULT null,
    `booking_date`                datetime(6)    DEFAULT null,
    `booking_status`              varchar(255)   DEFAULT null,
    `detail`                      tinytext,
    `end_time`                    datetime(6)    DEFAULT null,
    `number_of_team_member`       int            DEFAULT null,
    `number_of_training_sessions` int            DEFAULT null,
    `price`                       decimal(38, 2) DEFAULT null,
    `start_time`                  datetime(6)    DEFAULT null,
    `area_id`                     bigint             NOT NULL,
    `choreography_id`             bigint         DEFAULT null,
    `customer_id`                 bigint             NOT NULL,
    `dancer_id`                   bigint         DEFAULT null,
    `status_id`                   bigint             NOT NULL
);

CREATE TABLE `booking_feedback`
(
    `id`           bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`   datetime(6)  DEFAULT null,
    `updated_at`   datetime(6)  DEFAULT null,
    `comment`      varchar(255) DEFAULT null,
    `rating`       int          DEFAULT null,
    `booking_id`   bigint             NOT NULL,
    `from_user_id` bigint             NOT NULL,
    `status_id`    bigint             NOT NULL,
    `to_user_id`   bigint             NOT NULL
);

CREATE TABLE `booking_transaction`
(
    `id`         bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at` datetime(6) DEFAULT null,
    `updated_at` datetime(6) DEFAULT null,
    `price`      decimal(15, 2)     NOT NULL,
    `type`       tinytext           NOT NULL,
    `booking_id` bigint             NOT NULL,
    `status_id`  bigint             NOT NULL
);

CREATE TABLE `choreography`
(
    `id`              bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`      datetime(6)    DEFAULT null,
    `updated_at`      datetime(6)    DEFAULT null,
    `about`           varchar(255)   DEFAULT null,
    `bank_account`    varchar(255)   DEFAULT null,
    `price`           decimal(10, 2) DEFAULT null,
    `year_experience` int            DEFAULT null,
    `status_id`       bigint             NOT NULL,
    `user_id`         bigint             NOT NULL
);

CREATE TABLE `complain`
(
    `id`                 bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`         datetime(6)  DEFAULT null,
    `updated_at`         datetime(6)  DEFAULT null,
    `cancel_person_name` varchar(255) DEFAULT null,
    `content`            varchar(255) DEFAULT null,
    `time`               datetime(6)  DEFAULT null,
    `booking_id`         bigint             NOT NULL,
    `previous_status_id` bigint             NOT NULL,
    `status_id`          bigint             NOT NULL,
    `user_id`            bigint             NOT NULL
);

CREATE TABLE `crew_dance_group`
(
    `id`            bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`    datetime(6) DEFAULT null,
    `updated_at`    datetime(6) DEFAULT null,
    `dancer_name`   varchar(255)       NOT NULL,
    `dancer_status` varchar(255)       NOT NULL,
    `booking_id`    bigint             NOT NULL,
    `dancer_id`     bigint             NOT NULL
);

CREATE TABLE `dance_type`
(
    `id`          bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`  datetime(6)  DEFAULT null,
    `updated_at`  datetime(6)  DEFAULT null,
    `description` varchar(255) DEFAULT null,
    `type`        varchar(100) DEFAULT null
);

CREATE TABLE `dancer`
(
    `id`              bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`      datetime(6)    DEFAULT null,
    `updated_at`      datetime(6)    DEFAULT null,
    `about`           tinytext,
    `bank_account`    varchar(255)   DEFAULT null,
    `dance_crew_name` varchar(255)   DEFAULT null,
    `price`           decimal(10, 2) DEFAULT null,
    `team_size`       int            DEFAULT null,
    `year_experience` int            DEFAULT null,
    `status_id`       bigint             NOT NULL,
    `user_id`         bigint             NOT NULL
);

CREATE TABLE `dancer_dance_type`
(
    `dancer_id`     bigint NOT NULL,
    `dance_type_id` bigint NOT NULL,
    PRIMARY KEY (`dancer_id`, `dance_type_id`)
);

CREATE TABLE `dancers_work_area_list`
(
    `dancer_id` bigint NOT NULL,
    `area_id`   bigint NOT NULL,
    PRIMARY KEY (`dancer_id`, `area_id`)
);

CREATE TABLE `payment`
(
    `id`         bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at` datetime(6)  DEFAULT null,
    `updated_at` datetime(6)  DEFAULT null,
    `amount`     int          DEFAULT null,
    `order_code` varchar(255) DEFAULT null
);

CREATE TABLE `performance`
(
    `id`          bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`  datetime(6)  DEFAULT null,
    `updated_at`  datetime(6)  DEFAULT null,
    `description` varchar(255) DEFAULT null,
    `media_type`  varchar(255) DEFAULT null,
    `media_url`   varchar(255) DEFAULT null,
    `purpose`     varchar(255) DEFAULT null,
    `booking_id`  bigint       DEFAULT null,
    `status_id`   bigint             NOT NULL,
    `user_id`     bigint             NOT NULL
);

CREATE TABLE `permission`
(
    `id`         bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at` datetime(6)  DEFAULT null,
    `updated_at` datetime(6)  DEFAULT null,
    `name`       varchar(255) DEFAULT null
);

CREATE TABLE `role`
(
    `id`         bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at` datetime(6)  DEFAULT null,
    `updated_at` datetime(6)  DEFAULT null,
    `name`       varchar(255) DEFAULT null
);

CREATE TABLE `roles_permissions`
(
    `role_id`       bigint NOT NULL,
    `permission_id` bigint NOT NULL,
    PRIMARY KEY (`role_id`, `permission_id`)
);

CREATE TABLE `status`
(
    `id`          bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`  datetime(6)  DEFAULT null,
    `updated_at`  datetime(6)  DEFAULT null,
    `description` varchar(255) DEFAULT null,
    `status_name` varchar(100) DEFAULT null,
    `status_type` tinytext
);

CREATE TABLE `subscription`
(
    `id`         bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at` datetime(6)    DEFAULT null,
    `updated_at` datetime(6)    DEFAULT null,
    `content`    varchar(255)   DEFAULT null,
    `duration`   int            DEFAULT null,
    `name`       varchar(100)   DEFAULT null,
    `price`      decimal(10, 2) DEFAULT null,
    `status_id`  bigint             NOT NULL
);

CREATE TABLE `user_subscription`
(
    `id`              bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`      datetime(6) DEFAULT null,
    `updated_at`      datetime(6) DEFAULT null,
    `from_date`       datetime(6) DEFAULT null,
    `to_date`         datetime(6) DEFAULT null,
    `status_id`       bigint             NOT NULL,
    `subscription_id` bigint             NOT NULL,
    `user_id`         bigint             NOT NULL
);

CREATE TABLE `users`
(
    `id`         bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at` datetime(6)  DEFAULT null,
    `updated_at` datetime(6)  DEFAULT null,
    `age`        int          DEFAULT null,
    `avatar`     tinytext,
    `email`      varchar(255) DEFAULT null,
    `name`       varchar(255) DEFAULT null,
    `password`   varchar(255) DEFAULT null,
    `phone`      varchar(255) DEFAULT null,
    `area_id`    bigint       DEFAULT null,
    `status_id`  bigint             NOT NULL
);

CREATE TABLE `users_roles`
(
    `user_id` bigint NOT NULL,
    `role_id` bigint NOT NULL,
    PRIMARY KEY (`user_id`, `role_id`)
);

CREATE TABLE `wallet`
(
    `id`         bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at` datetime(6)    DEFAULT null,
    `updated_at` datetime(6)    DEFAULT null,
    `balance`    decimal(15, 2) DEFAULT '0.00',
    `status_id`  bigint             NOT NULL,
    `user_id`    bigint             NOT NULL
);

CREATE TABLE `wallet_transaction`
(
    `id`          bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
    `created_at`  datetime(6)  DEFAULT null,
    `updated_at`  datetime(6)  DEFAULT null,
    `amount`      decimal(15, 2)     NOT NULL,
    `description` varchar(255) DEFAULT null,
    `type`        varchar(20)  DEFAULT null,
    `booking_id`  bigint       DEFAULT null,
    `payment_id`  bigint       DEFAULT null,
    `status_id`   bigint             NOT NULL,
    `wallet_id`   bigint             NOT NULL
);

CREATE INDEX `FK1nsv4iwccm87ae6a5eoqq5xhb` ON `area` (`status_id`);

CREATE INDEX `FKj29bwhn1j6sq9mak0xgjqmuf5` ON `booking` (`area_id`);

CREATE INDEX `FK9bfpmfc19q1s22x1hod2y0jtq` ON `booking` (`choreography_id`);

CREATE INDEX `FKkp65eh2qfgadj8yqc8r0xb04w` ON `booking` (`customer_id`);

CREATE INDEX `FK14d52g8g50ii0a082teb79pil` ON `booking` (`dancer_id`);

CREATE INDEX `FKedlrxprmd6gwmvlom5iia9q99` ON `booking` (`status_id`);

CREATE INDEX `FKklmfgqxrq5gctybfo1xedywla` ON `booking_feedback` (`booking_id`);

CREATE INDEX `FKfhbnbt64x7dd888usetvxo33w` ON `booking_feedback` (`from_user_id`);

CREATE INDEX `FK8mgt32ll6olq85dcvuavoms52` ON `booking_feedback` (`status_id`);

CREATE INDEX `FKsa0g8nmxdpskhe132a5wmqhs7` ON `booking_feedback` (`to_user_id`);

CREATE INDEX `FKfspau37n41ejwuf8dqefdkp15` ON `booking_transaction` (`booking_id`);

CREATE INDEX `FKj1p8k7qek9yacp1ce55dqs3aw` ON `booking_transaction` (`status_id`);

CREATE INDEX `FK1sif5lg3t9qriwav50k9u3stc` ON `choreography` (`status_id`);

CREATE INDEX `FKaro153xw5y8007epxhv2j8d9v` ON `choreography` (`user_id`);

CREATE INDEX `FKn4w0amjgi43b0penkxa1d4dk8` ON `complain` (`booking_id`);

CREATE INDEX `FKrp98ucs5gmr2jk7tvcajfn1fn` ON `complain` (`previous_status_id`);

CREATE INDEX `FK4uenuxagm7bwwe642wgp5bwse` ON `complain` (`status_id`);

CREATE INDEX `FKew33kilj1riporu66s01c4wrg` ON `complain` (`user_id`);

CREATE INDEX `FKgt8ecvh7do5ddr7ywd5yifmgi` ON `crew_dance_group` (`booking_id`);

CREATE INDEX `FKcuwo2fxrn49a8382eot4k2qdc` ON `crew_dance_group` (`dancer_id`);

CREATE INDEX `FK6semj6ihlmjwa4gvtrfrtbydj` ON `dancer` (`status_id`);

CREATE INDEX `FK93a3sfy57ynn0x6i6dwlvyipx` ON `dancer` (`user_id`);

CREATE INDEX `FK6xaiar9mxeo6n6blmerpioeo8` ON `dancer_dance_type` (`dance_type_id`);

CREATE INDEX `FKmvpdluvbg6j0ajsu9atfo7ee5` ON `dancers_work_area_list` (`area_id`);

CREATE INDEX `FKsljp2p0aqekyppeh007md5y0` ON `performance` (`booking_id`);

CREATE INDEX `FK8sam0gkv7e7nxo6xpnrcpjulc` ON `performance` (`status_id`);

CREATE INDEX `FKgnrih50e9vd2u791msuqhg73a` ON `performance` (`user_id`);

CREATE INDEX `FKboeuhl31go7wer3bpy6so7exi` ON `roles_permissions` (`permission_id`);

CREATE INDEX `FKfqxlybtdvehorqmb7iqdv8mxy` ON `subscription` (`status_id`);

CREATE INDEX `FKgnxq54b25ymhb76ws4fuw8089` ON `user_subscription` (`status_id`);

CREATE INDEX `FKhaqil7thjcrmntsjy8er8akjy` ON `user_subscription` (`subscription_id`);

CREATE INDEX `FKn4xrjha3c12vp530y3j0ogef2` ON `user_subscription` (`user_id`);

CREATE UNIQUE INDEX `UK6dotkott2kjsp8vw4d0m25fb7` ON `users` (`email`);

CREATE INDEX `FKiqs16mtikgwpdkjymojji25du` ON `users` (`area_id`);

CREATE INDEX `FK3m08uc0bd36m6tgp3g65m20dl` ON `users` (`status_id`);

CREATE INDEX `FKt4v0rrweyk393bdgt107vdx0x` ON `users_roles` (`role_id`);

CREATE UNIQUE INDEX `UKhgee4p1hiwadqinr0avxlq4eb` ON `wallet` (`user_id`);

CREATE INDEX `FK2yf0yww3bleo7ykpyrbnsrnlx` ON `wallet` (`status_id`);

CREATE UNIQUE INDEX `UKa75nj6wacd70sxp09d7e4eu3y` ON `wallet_transaction` (`payment_id`);

CREATE INDEX `FKehh4m6kge91sma89mevr3vpxv` ON `wallet_transaction` (`booking_id`);

CREATE INDEX `FK11vmkjge2edps2t7hy3gjgbip` ON `wallet_transaction` (`status_id`);

CREATE INDEX `FK6cnvafp3a0xhbs0eh9w26sett` ON `wallet_transaction` (`wallet_id`);

ALTER TABLE `area`
    ADD CONSTRAINT `FK1nsv4iwccm87ae6a5eoqq5xhb` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `booking`
    ADD CONSTRAINT `FK14d52g8g50ii0a082teb79pil` FOREIGN KEY (`dancer_id`) REFERENCES `dancer` (`id`);

ALTER TABLE `booking`
    ADD CONSTRAINT `FK9bfpmfc19q1s22x1hod2y0jtq` FOREIGN KEY (`choreography_id`) REFERENCES `choreography` (`id`);

ALTER TABLE `booking`
    ADD CONSTRAINT `FKedlrxprmd6gwmvlom5iia9q99` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `booking`
    ADD CONSTRAINT `FKj29bwhn1j6sq9mak0xgjqmuf5` FOREIGN KEY (`area_id`) REFERENCES `area` (`id`);

ALTER TABLE `booking`
    ADD CONSTRAINT `FKkp65eh2qfgadj8yqc8r0xb04w` FOREIGN KEY (`customer_id`) REFERENCES `users` (`id`);

ALTER TABLE `booking_feedback`
    ADD CONSTRAINT `FK8mgt32ll6olq85dcvuavoms52` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `booking_feedback`
    ADD CONSTRAINT `FKfhbnbt64x7dd888usetvxo33w` FOREIGN KEY (`from_user_id`) REFERENCES `users` (`id`);

ALTER TABLE `booking_feedback`
    ADD CONSTRAINT `FKklmfgqxrq5gctybfo1xedywla` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`);

ALTER TABLE `booking_feedback`
    ADD CONSTRAINT `FKsa0g8nmxdpskhe132a5wmqhs7` FOREIGN KEY (`to_user_id`) REFERENCES `users` (`id`);

ALTER TABLE `booking_transaction`
    ADD CONSTRAINT `FKfspau37n41ejwuf8dqefdkp15` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`);

ALTER TABLE `booking_transaction`
    ADD CONSTRAINT `FKj1p8k7qek9yacp1ce55dqs3aw` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `choreography`
    ADD CONSTRAINT `FK1sif5lg3t9qriwav50k9u3stc` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `choreography`
    ADD CONSTRAINT `FKaro153xw5y8007epxhv2j8d9v` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

ALTER TABLE `complain`
    ADD CONSTRAINT `FK4uenuxagm7bwwe642wgp5bwse` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `complain`
    ADD CONSTRAINT `FKew33kilj1riporu66s01c4wrg` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

ALTER TABLE `complain`
    ADD CONSTRAINT `FKn4w0amjgi43b0penkxa1d4dk8` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`);

ALTER TABLE `complain`
    ADD CONSTRAINT `FKrp98ucs5gmr2jk7tvcajfn1fn` FOREIGN KEY (`previous_status_id`) REFERENCES `status` (`id`);

ALTER TABLE `crew_dance_group`
    ADD CONSTRAINT `FKcuwo2fxrn49a8382eot4k2qdc` FOREIGN KEY (`dancer_id`) REFERENCES `dancer` (`id`);

ALTER TABLE `crew_dance_group`
    ADD CONSTRAINT `FKgt8ecvh7do5ddr7ywd5yifmgi` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`);

ALTER TABLE `dancer`
    ADD CONSTRAINT `FK6semj6ihlmjwa4gvtrfrtbydj` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `dancer`
    ADD CONSTRAINT `FK93a3sfy57ynn0x6i6dwlvyipx` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

ALTER TABLE `dancer_dance_type`
    ADD CONSTRAINT `FK6xaiar9mxeo6n6blmerpioeo8` FOREIGN KEY (`dance_type_id`) REFERENCES `dance_type` (`id`);

ALTER TABLE `dancer_dance_type`
    ADD CONSTRAINT `FKgv3vtfe62374sbqph67hwqp3u` FOREIGN KEY (`dancer_id`) REFERENCES `dancer` (`id`);

ALTER TABLE `dancers_work_area_list`
    ADD CONSTRAINT `FKgv7rxr2b6y3e3yuidmlgumam1` FOREIGN KEY (`dancer_id`) REFERENCES `dancer` (`id`);

ALTER TABLE `dancers_work_area_list`
    ADD CONSTRAINT `FKmvpdluvbg6j0ajsu9atfo7ee5` FOREIGN KEY (`area_id`) REFERENCES `area` (`id`);

ALTER TABLE `performance`
    ADD CONSTRAINT `FK8sam0gkv7e7nxo6xpnrcpjulc` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `performance`
    ADD CONSTRAINT `FKgnrih50e9vd2u791msuqhg73a` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

ALTER TABLE `performance`
    ADD CONSTRAINT `FKsljp2p0aqekyppeh007md5y0` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`);

ALTER TABLE `roles_permissions`
    ADD CONSTRAINT `FK4hrolwj4ned5i7qe8kyiaak6m` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`);

ALTER TABLE `roles_permissions`
    ADD CONSTRAINT `FKboeuhl31go7wer3bpy6so7exi` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`id`);

ALTER TABLE `subscription`
    ADD CONSTRAINT `FKfqxlybtdvehorqmb7iqdv8mxy` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `user_subscription`
    ADD CONSTRAINT `FKgnxq54b25ymhb76ws4fuw8089` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `user_subscription`
    ADD CONSTRAINT `FKhaqil7thjcrmntsjy8er8akjy` FOREIGN KEY (`subscription_id`) REFERENCES `subscription` (`id`);

ALTER TABLE `user_subscription`
    ADD CONSTRAINT `FKn4xrjha3c12vp530y3j0ogef2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

ALTER TABLE `users`
    ADD CONSTRAINT `FK3m08uc0bd36m6tgp3g65m20dl` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `users`
    ADD CONSTRAINT `FKiqs16mtikgwpdkjymojji25du` FOREIGN KEY (`area_id`) REFERENCES `area` (`id`);

ALTER TABLE `users_roles`
    ADD CONSTRAINT `FK2o0jvgh89lemvvo17cbqvdxaa` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

ALTER TABLE `users_roles`
    ADD CONSTRAINT `FKt4v0rrweyk393bdgt107vdx0x` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`);

ALTER TABLE `wallet`
    ADD CONSTRAINT `FK2yf0yww3bleo7ykpyrbnsrnlx` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `wallet`
    ADD CONSTRAINT `FKgbusavqq0bdaodex4ee6v0811` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

ALTER TABLE `wallet_transaction`
    ADD CONSTRAINT `FK11vmkjge2edps2t7hy3gjgbip` FOREIGN KEY (`status_id`) REFERENCES `status` (`id`);

ALTER TABLE `wallet_transaction`
    ADD CONSTRAINT `FK1cwhxkfqwkexecipihubp4phe` FOREIGN KEY (`payment_id`) REFERENCES `payment` (`id`);

ALTER TABLE `wallet_transaction`
    ADD CONSTRAINT `FK6cnvafp3a0xhbs0eh9w26sett` FOREIGN KEY (`wallet_id`) REFERENCES `wallet` (`id`);

ALTER TABLE `wallet_transaction`
    ADD CONSTRAINT `FKehh4m6kge91sma89mevr3vpxv` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`);
