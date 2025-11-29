DO
$$
    DECLARE
        new_user_id             BIGINT;
        new_choreography_id     BIGINT;
        profile_id              BIGINT;
        performance_id          BIGINT;
        i                       INT;
        choreographer_role_id   BIGINT;
        active_status_id        BIGINT   := (SELECT id
                                             FROM status
                                             WHERE status_name = 'USER_ACTIVE');
        choreographer_status_id BIGINT   := (SELECT id
                                             FROM status
                                             WHERE status_name = 'CHOREOGRAPHER_ACTIVE');
        default_password        TEXT     := '$2a$10$A3cSHX4ZbsoHvMIm0tlCVuB8SnUgKnm8TwBTmwTDhPIAet9sPDx7G';
        choreography_count      INT;
        area_ids                BIGINT[] := ARRAY [
            (SELECT id
             FROM area
             WHERE ward LIKE '%Phường Thủ Dầu Một%'),
            (SELECT id
             FROM area
             WHERE ward LIKE '%Phường Sài Gòn%'),
            (SELECT id
             FROM area
             WHERE ward LIKE '%Phường Tân Thới Hiệp%'),
            (SELECT id
             FROM area
             WHERE ward LIKE '%Phường Bến Thành%')
            ];
        dance_type_ids          BIGINT[] := ARRAY [
            (SELECT id
             FROM dance_type
             WHERE type = 'Hip Hop'),
            (SELECT id
             FROM dance_type
             WHERE type = 'Ballet'),
            (SELECT id
             FROM dance_type
             WHERE type = 'Locking'),
            (SELECT id
             FROM dance_type
             WHERE type = 'Popping')
            ];
        choreographer_names     TEXT[]   := ARRAY [
            'Choreo Master', 'Dance Guru', 'Move Maker', 'Rhythm King', 'Groove Expert',
            'Beat Bender', 'Style Sage', 'Flow Creator', 'Sync Star', 'Tempo Titan',
            'Harmony Hero', 'Cadence Chief'
            ];
        exp_titles              TEXT[]   := ARRAY ['Lead Choreographer', 'Dance Instructor', 'Performance Director', 'Workshop Facilitator'];
        exp_subjects            TEXT[]   := ARRAY ['Hip Hop', 'Ballet', 'Locking', 'Popping', 'Voguing', 'Krumping'];
        exp_years               TEXT[]   := ARRAY ['3 years', '5 years', '7 years', '10+ years'];
        video_urls              TEXT[]   := ARRAY [
            'https://www.youtube.com/watch?v=dQw4w9WgXcQ',
            'https://www.youtube.com/watch?v=oHg5SJYRHA0',
            'https://www.youtube.com/watch?v=kJQP7kiw5Fk',
            'https://www.youtube.com/watch?v=y6120QOlsfU'
            ];
        image_urls              TEXT[]   := ARRAY [
            'https://picsum.photos/seed/choreo1/800/600',
            'https://picsum.photos/seed/choreo2/800/600',
            'https://picsum.photos/seed/choreo3/800/600',
            'https://picsum.photos/seed/choreo4/800/600'
            ];
        achievement_examples    TEXT[]   := ARRAY [
            'Awarded Best Choreography 2023',
            'Featured in International Dance Festival',
            'Top Choreographer of the Year',
            'Directed Viral Dance Challenge'
            ];
        extra_service_names     TEXT[]   := ARRAY [
            'Biên đạo riêng',
            'Tổ chức Workshop biên đạo',
            'Huấn luyện biểu diễn',
            'Tư vấn chuyên môn Online',
            'Dàn dựng sân khấu & Đội hình',
            'Dàn dựng bài thi đấu'
            ];
    BEGIN
        -- Check if choreographers already exist
        SELECT COUNT(*) INTO choreography_count FROM choreography WHERE nick_name = ANY (choreographer_names);

        IF choreography_count >= 12 THEN
            RAISE NOTICE 'Choreographers already exist, skipping choreographer creation.';
            RETURN;
        END IF;

        SELECT id INTO choreographer_role_id FROM role WHERE name = 'CHOREOGRAPHY';

        IF choreographer_role_id IS NULL THEN
            INSERT INTO role (name, created_at, updated_at)
            VALUES ('CHOREOGRAPHY', NOW(), NOW())
            RETURNING id INTO choreographer_role_id;
            RAISE NOTICE 'Created role CHOREOGRAPHER with id = %', choreographer_role_id;
        END IF;

        FOR i IN 1..12
            LOOP
                -- Check if user already exists
                IF EXISTS (SELECT 1 FROM users WHERE email = 'choreographer' || i || '@gmail.com') THEN
                    RAISE NOTICE 'User choreographer%d already exists, skipping.', i;
                    CONTINUE;
                END IF;

                -- Create user
                INSERT INTO users (user_uuid, email, password, name, phone, active, status_id, avatar, created_at,
                                   updated_at)
                VALUES (gen_random_uuid(),
                        'choreographer' || i || '@gmail.com',
                        default_password,
                        choreographer_names[i],
                        '091' || LPAD(i::text, 7, '0'),
                        true,
                        active_status_id,
                        'https://picsum.photos/seed/choreo' || i || '/300/300',
                        NOW(), NOW())
                RETURNING id INTO new_user_id;

                -- Wallet + assign role
                INSERT INTO wallet (user_id, balance, updated_at, created_at) VALUES (new_user_id, 0, NOW(), NOW());
                INSERT INTO users_roles (user_id, role_id)
                VALUES (new_user_id, choreographer_role_id)
                ON CONFLICT (user_id, role_id) DO NOTHING;

                -- Create choreography
                INSERT INTO choreography (nick_name, about, price, year_experience, status_id, user_id, bank_account,
                                          identification_document, business_license, vector_last_synced_at, created_at,
                                          updated_at)
                VALUES (choreographer_names[i],
                        'Professional choreographer specializing in creative dance routines and performances',
                        6000000 + (i * 300000),
                        4 + (i % 6),
                        choreographer_status_id,
                        new_user_id,
                        '97042200' || LPAD(i::text, 10, '0'),
                        'https://picsum.photos/seed/id_choreo_' || i || '/800/600',
                        'https://picsum.photos/seed/license_choreo_' || i || '/800/600',
                        NULL, NOW(), NOW())
                RETURNING id INTO new_choreography_id;

                -- Areas (2 distinct per choreographer)
                INSERT INTO area_choreographer_list (choreographer_id, area_id)
                VALUES (new_choreography_id, area_ids[1 + (i % 4)]),
                       (new_choreography_id, area_ids[1 + ((i + 2) % 4)]);

                -- Dance types (2 distinct per)
                INSERT INTO choreographer_dance_type (choreography_id, dance_type_id)
                VALUES (new_choreography_id, dance_type_ids[1 + (i % 4)]),
                       (new_choreography_id, dance_type_ids[1 + ((i + 2) % 4)]);

                -- Extra services (1-2 per)
                FOR j IN 1..(1 + (i % 2))
                    LOOP
                        INSERT INTO extra_service (name, description, price, status_id, choreography_id, updated_at,
                                                   created_at)
                        VALUES (extra_service_names[j],
                                'Professional ' || lower(extra_service_names[j]) || ' service',
                                1000000 + (j * 200000),
                                active_status_id,
                                new_choreography_id, NOW(), NOW());
                    END LOOP;

                -- Create profile (1 per choreography)
                INSERT INTO choreographer_profile (choreography_id, created_at, updated_at)
                VALUES (new_choreography_id, NOW(), NOW())
                RETURNING id INTO profile_id;

                -- Profile videos (1-2)
                FOR j IN 1..(1 + (i % 2))
                    LOOP
                        INSERT INTO choreographer_profile_videos (profile_id, video_url)
                        VALUES (profile_id, video_urls[j]);
                    END LOOP;

                -- Profile images (1-2)
                FOR j IN 1..(1 + (i % 2))
                    LOOP
                        INSERT INTO choreographer_profile_images (profile_id, image_url)
                        VALUES (profile_id, image_urls[j]);
                    END LOOP;

                -- Profile achievements (1-2)
                FOR j IN 1..(1 + (i % 2))
                    LOOP
                        INSERT INTO choreographer_profile_achievements (profile_id, achievement)
                        VALUES (profile_id, achievement_examples[j]);
                    END LOOP;

                -- Profile experiences (2-3)
                FOR j IN 1..(2 + (i % 2))
                    LOOP
                        INSERT INTO choreographer_experiences (profile_id, experience_index, title, subject, years,
                                                               created_at, updated_at)
                        VALUES (profile_id,
                                j - 1,
                                exp_titles[1 + ((i + j) % 4)],
                                exp_subjects[1 + ((i + j) % 6)],
                                exp_years[1 + ((i + j) % 4)],
                                NOW(), NOW());
                    END LOOP;

                -- Performances (1-2 per)
                FOR j IN 1..(1 + (i % 2))
                    LOOP
                        INSERT INTO performance (description, purpose, status_id, choreographer_id, created_at,
                                                 updated_at)
                        VALUES ('Sample performance ' || j || ' by ' || choreographer_names[i],
                                'Showcase choreography skills',
                                active_status_id,
                                new_choreography_id, NOW(), NOW())
                        RETURNING id INTO performance_id;

                        -- Performance videos/images
                        INSERT INTO performance_videos (performance_id, video_url)
                        VALUES (performance_id, video_urls[j]);

                        INSERT INTO performance_images (performance_id, image_url)
                        VALUES (performance_id, image_urls[j]);
                    END LOOP;

                RAISE NOTICE 'Created choreographer %: % (id = %)', i, choreographer_names[i], new_choreography_id;
            END LOOP;

        RAISE NOTICE 'ĐÃ TẠO/XỬ LÝ XONG 12 CHOREOGRAPHER HOÀN CHỈNH!';
    END
$$;

DO
$$
    DECLARE
        choreographer_record RECORD;
        performance_id       BIGINT;
        active_status_id     BIGINT := (SELECT id
                                        FROM status
                                        WHERE status_name = 'USER_ACTIVE');
        performance_count    INT;
        video_urls           TEXT[] := ARRAY [
            'https://www.youtube.com/watch?v=dQw4w9WgXcQ',
            'https://www.youtube.com/watch?v=oHg5SJYRHA0',
            'https://www.youtube.com/watch?v=kJQP7kiw5Fk',
            'https://www.youtube.com/watch?v=y6120QOlsfU'
            ];
        image_urls           TEXT[] := ARRAY [
            'https://picsum.photos/seed/choreo_perf1/800/600',
            'https://picsum.photos/seed/choreo_perf2/800/600',
            'https://picsum.photos/seed/choreo_perf3/800/600',
            'https://picsum.photos/seed/choreo_perf4/800/600'
            ];

    BEGIN
        -- Check if performances already exist for choreographers
        SELECT COUNT(*) INTO performance_count FROM performance WHERE choreographer_id IS NOT NULL;

        IF performance_count > 0 THEN
            RAISE NOTICE 'Performances for choreographers already exist, skipping performance creation.';
            RETURN;
        END IF;

        FOR choreographer_record IN SELECT id, nick_name FROM choreography ORDER BY id LIMIT 12
            LOOP
                -- Create 1-2 performances per choreographer
                FOR j IN 1..(1 + (choreographer_record.id % 2))
                    LOOP
                        INSERT INTO performance (description, purpose, status_id, choreographer_id, booking_id,
                                                 created_at, updated_at)
                        VALUES ('Sample performance ' || j || ' by ' || choreographer_record.nick_name,
                                'Showcase choreography skills',
                                active_status_id,
                                choreographer_record.id,
                                NULL, -- booking can be null
                                NOW(), NOW())
                        RETURNING id INTO performance_id;

                        -- Add videos and images
                        INSERT INTO performance_videos (performance_id, video_url)
                        VALUES (performance_id, video_urls[j]);

                        INSERT INTO performance_images (performance_id, image_url)
                        VALUES (performance_id, image_urls[j]);

                        RAISE NOTICE 'Created performance % for choreographer %', j, choreographer_record.id;
                    END LOOP;
            END LOOP;

        RAISE NOTICE 'ĐÃ TẠO/XỬ LÝ XONG PERFORMANCES CHO 12 CHOREOGRAPHER!';
    END
$$;


DO
$$
    DECLARE
        base_subscription_id        BIGINT;
        active_status_id            BIGINT := (SELECT id
                                               FROM status
                                               WHERE status_name = 'SUBSCRIPTION_ACTIVE');
        user_subscription_status_id BIGINT := (SELECT id
                                               FROM status
                                               WHERE status_name = 'USER_SUBSCRIPTION_ACTIVE');
        subscription_count          INT;
        user_sub_count              INT;

    BEGIN
        SELECT COUNT(*) INTO subscription_count FROM subscription WHERE name = 'SUBSCRIPTION_BASE';

        IF subscription_count = 0 THEN
            INSERT INTO subscription (content, duration, name, price, status_id, created_at, updated_at)
            VALUES ('Gói cơ bản',
                    30,
                    'SUBSCRIPTION_BASE',
                    0.00,
                    active_status_id,
                    NOW(), NOW())
            RETURNING id INTO base_subscription_id;

            INSERT INTO subscription_permission (permission_name, value, subscription_id)
            VALUES ('BASE_MAX_TEAM_SIZE', 15, base_subscription_id),
                   ('BASE_MAX_BOOKING', 4, base_subscription_id);

            RAISE NOTICE 'Created BASE subscription with id = %', base_subscription_id;
        ELSE
            SELECT id INTO base_subscription_id FROM subscription WHERE name = 'SUBSCRIPTION_BASE';
        END IF;

        SELECT COUNT(*)
        INTO user_sub_count
        FROM user_subscription us
                 JOIN users u ON us.user_id = u.id
                 JOIN users_roles ur ON u.id = ur.user_id
                 JOIN role r ON ur.role_id = r.id
        WHERE r.name = 'CHOREOGRAPHY';

        IF user_sub_count > 0 THEN
            RAISE NOTICE 'User subscriptions for choreographers already exist, skipping assignment.';
            RETURN;
        END IF;

        INSERT INTO user_subscription (from_date, to_date, status_id, subscription_id, user_id, created_at, updated_at,
                                       is_active)
        SELECT NOW(),
               NOW() + INTERVAL '30 days',
               user_subscription_status_id,
               base_subscription_id,
               u.id,
               NOW(),
               NOW(),
               true
        FROM users u
                 JOIN users_roles ur ON u.id = ur.user_id
                 JOIN role r ON ur.role_id = r.id
        WHERE r.name = 'CHOREOGRAPHY';

        RAISE NOTICE 'Assigned BASE subscription to all choreographers.';
    END
$$;
