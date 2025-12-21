DO
$$
    DECLARE
        new_user_id             BIGINT;
        new_dancer_id           BIGINT;
        i                       INT;
        profile_id              BIGINT;
        dancer_role_id          BIGINT;
        active_status_id        BIGINT   := (SELECT id
                                             FROM status
                                             WHERE status_name = 'USER_ACTIVE');
        dancer_status_id        BIGINT   := (SELECT id
                                             FROM status
                                             WHERE status_name = 'DANCER_ACTIVE');
        extra_service_status_id BIGINT   := (SELECT id
                                             FROM status
                                             WHERE status_name = 'GENERAL_TYPE_ACTIVE');
        default_password        TEXT     := '$2a$10$A3cSHX4ZbsoHvMIm0tlCVuB8SnUgKnm8TwBTmwTDhPIAet9sPDx7G';
        dancer_count            INT;
        performance_id          BIGINT;
        -- Use first 4 areas from the database (safer approach)
        area_ids                BIGINT[];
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
        dancer_names            TEXT[]   := ARRAY [
            'Lyric Crew', 'Storm Bboy', 'Fire Girls', 'Vogue Venus', 'K-pop Illusion',
            'Heels Up', 'Waack Queens', 'Groove Nation', 'DN Breakers', 'Flow Motion',
            'Hanoi Poppers', 'Locking Legends'
            ];
        extra_service_names     TEXT[]   := ARRAY [
            'Biên đạo theo yêu cầu',
            'Biểu diễn sự kiện',
            'Tổ chức Workshop',
            'Dạy kèm nhảy 1:1',
            'Biên đạo tiệc cưới',
            'Biên đạo MV/Quảng cáo',
            'Biểu diễn flashmob',
            'Dạy nhảy nhóm',
            'Biên đạo show thời trang',
            'Biểu diễn lễ hội',
            'Biên đạo TikTok/Reels',
            'Tổ chức team building nhảy'
            ];
        exp_titles              TEXT[]   := ARRAY [
            'Lead Choreographer', 'Dance Instructor', 'Performance Director', 'Workshop Facilitator',
            'Stage Manager', 'Creative Director', 'Dance Captain', 'Artistic Coordinator',
            'Movement Coach', 'Show Producer', 'Talent Scout', 'Dance Therapist'
            ];
        exp_subjects            TEXT[]   := ARRAY [
            'Hip Hop', 'Ballet', 'Locking', 'Popping', 'Voguing', 'Krumping',
            'Contemporary', 'Jazz', 'Breaking', 'House', 'Waacking', 'Dancehall',
            'K-pop', 'Latin', 'Salsa', 'Tango'
            ];
        exp_years               TEXT[]   := ARRAY [
            '1 year', '2 years', '3 years', '4 years', '5 years', '6 years',
            '7 years', '8 years', '9 years', '10+ years', '12+ years', '15+ years'
            ];
        video_urls              TEXT[]   := ARRAY [
            'https://youtu.be/g_l-ps0Hrv4?si=w6xokj_msTmxJPGF',
            'https://youtu.be/l_hnizSzJA4?si=ZCWRJs1D_tymd-mY',
            'https://youtu.be/VOj_xsc-EBM?si=HWy3xGUnkrAPYmZP',
            'https://youtu.be/7zrqjb77QaE?si=BybSsKaG_NcyueDd',
            'https://youtu.be/y1iSjekaeKM?si=060RvSPzT_p1uHpi',
            'https://youtu.be/SjEG3PPGbOA?si=MW1VM6KEyhEH5gZI'
            ];
        image_urls              TEXT[]   := ARRAY [
            'https://picsum.photos/seed/choreo1/800/600',
            'https://picsum.photos/seed/choreo2/800/600',
            'https://picsum.photos/seed/choreo3/800/600',
            'https://picsum.photos/seed/choreo4/800/600'
            ];
        achievement_examples    TEXT[]   := ARRAY [
            'Được trao giải Biên đạo xuất sắc nhất năm 2025',
            'Tham gia Liên hoan Múa Quốc tế',
            'Biên đạo múa hàng đầu của năm',
            'Đạo diễn Thử thách Vũ đạo lan truyền',
            'Giải nhất cuộc thi nhảy toàn quốc 2024',
            'Biên đạo cho MV ca sĩ nổi tiếng',
            'Huấn luyện viên chương trình truyền hình',
            'Biểu diễn tại sự kiện quốc tế',
            'Sáng lập học viện nhảy uy tín',
            'Đạt chứng chỉ quốc tế về biên đạo',
            'Giám khảo cuộc thi nhảy lớn',
            'Biên đạo flashmob kỷ lục Việt Nam'
            ];
        -- Team member names for crew dance groups
        member_first_names      TEXT[]   := ARRAY [
            'Minh', 'Huy', 'Linh', 'Trang', 'Khoa', 'Thảo', 'Đức', 'Mai', 'Tuấn', 'Ngọc',
            'Phúc', 'Lan', 'Bình', 'Hồng', 'Sơn', 'Yến', 'Quang', 'Tâm', 'Hùng', 'Vy'
            ];
        member_last_names       TEXT[]   := ARRAY [
            'Nguyễn', 'Trần', 'Lê', 'Phạm', 'Hoàng', 'Vũ', 'Đặng', 'Bùi', 'Đỗ', 'Ngô'
            ];
        member_descriptions     TEXT[]   := ARRAY [
            'Vũ công chính, chuyên Hip Hop',
            'Vũ công phụ, chuyên Locking',
            'Lead dancer, chuyên Popping',
            'Vũ công freestyle, đa năng',
            'Vũ công chuyên biểu diễn sân khấu',
            'Vũ công backup, chuyên Ballet',
            'Vũ công chuyên biên đạo nhóm',
            'Vũ công chuyên solo performance'
            ];
        crew_member_status_id   BIGINT;
        member_count            INT;
    BEGIN
        -- Ensure DANCE_CREW_ACTIVE status exists
        IF NOT EXISTS (SELECT 1 FROM status WHERE status_name = 'DANCE_CREW_ACTIVE') THEN
            INSERT INTO status (status_type, status_name, description, active, created_at, updated_at)
            VALUES ('DANCE', 'DANCE_CREW_ACTIVE', 'Thành viên nhóm nhảy đang hoạt động', true, NOW(), NOW());
        END IF;

        SELECT id INTO crew_member_status_id FROM status WHERE status_name = 'DANCE_CREW_ACTIVE';

        -- Get first 4 available areas from the database
        SELECT ARRAY_AGG(id ORDER BY id) INTO area_ids FROM (SELECT id FROM area LIMIT 4) AS sub;
        IF area_ids IS NULL OR array_length(area_ids, 1) < 4 THEN
            RAISE NOTICE 'Warning: Less than 4 areas found in database, dancers may have limited work areas.';
            -- Fallback: use whatever areas exist
            SELECT ARRAY_AGG(id ORDER BY id) INTO area_ids FROM (SELECT id FROM area LIMIT 10) AS sub;
        END IF;

        -- Check if dancers already exist
        SELECT COUNT(*) INTO dancer_count FROM dancer WHERE dance_crew_name = ANY (dancer_names);

        IF dancer_count >= 12 THEN
            RAISE NOTICE 'Dancers already exist, skipping dancer creation.';
            RETURN;
        END IF;

        SELECT id INTO dancer_role_id FROM role WHERE name = 'DANCER';

        IF dancer_role_id IS NULL THEN
            INSERT INTO role (name, updated_at, created_at)
            VALUES ('DANCER', NOW(), NOW())
            RETURNING id INTO dancer_role_id;
            RAISE NOTICE 'Created role DANCER with id = %', dancer_role_id;
        END IF;

        FOR i IN 1..12
            LOOP
                -- Check if user already exists
                IF EXISTS (SELECT 1 FROM users WHERE email = 'dancer' || i || '@gmail.com') THEN
                    RAISE NOTICE 'User dancer%d already exists, skipping.', i;
                    CONTINUE;
                END IF;

                INSERT INTO users (user_uuid, email, password, name, phone, active, status_id, avatar, created_at,
                                   updated_at, gender, age)
                VALUES (gen_random_uuid(),
                        'dancer' || i || '@gmail.com',
                        default_password,
                        dancer_names[i],
                        '090' || LPAD(i::text, 7, '0'),
                        true,
                        active_status_id,
                        'https://picsum.photos/seed/dancer' || i || '/300/300',
                        NOW(), NOW(),
                        (i % 2 = 0),
                        20 + i)
                RETURNING id INTO new_user_id;

                INSERT INTO wallet (user_id, balance, created_at,
                                    updated_at)
                VALUES (new_user_id, 0, now(), now());
                INSERT INTO users_roles (user_id, role_id)
                VALUES (new_user_id, dancer_role_id)
                ON CONFLICT (user_id, role_id) DO NOTHING;

                -- Increase team_size so crews are larger (range 8..12)
                INSERT INTO dancer (user_id, status_id, dance_crew_name, price, team_size, year_experience, about,
                                    bank_account, identification_document, business_license, created_at, updated_at,
                                    vector_synced)
                VALUES (new_user_id, dancer_status_id,
                        dancer_names[i],
                        5000000 + (i * 500000),
                        8 + (i % 5),
                        3 + (i % 8),
                        'Đội ngũ vũ công chuyên nghiệp - sẵn sàng cho các sự kiện',
                        '97042200' || LPAD(i::text, 10, '0'),
                        'https://picsum.photos/seed/id_' || i || '/800/600',
                        'https://picsum.photos/seed/license_' || i || '/800/600', NOW(), NOW(), null)
                RETURNING id INTO new_dancer_id;

                -- Insert work areas (only if areas exist)
                IF area_ids IS NOT NULL AND array_length(area_ids, 1) > 0 THEN
                    INSERT INTO dancers_work_area_list (dancer_id, area_id)
                    VALUES (new_dancer_id, area_ids[1 + (i % array_length(area_ids, 1))]),
                           (new_dancer_id, area_ids[1 + ((i + 1) % array_length(area_ids, 1))])
                    ON CONFLICT ON CONSTRAINT dancers_work_area_list_pkey DO NOTHING;
                END IF;

                INSERT INTO dancer_dance_type (dancer_id, dance_type_id)
                VALUES (new_dancer_id, dance_type_ids[1 + (i % 3)]),
                       (new_dancer_id, dance_type_ids[2 + (i % 2)])
                ON CONFLICT (dancer_id, dance_type_id) DO NOTHING;

                -- Extra services (2-3 per dancer)
                FOR j IN 1..(2 + (i % 2))
                    LOOP
                        INSERT INTO extra_service (name, description, price, status_id, dancer_id, created_at,
                                                   updated_at)
                        VALUES (extra_service_names[1 + ((i + j) % 12)],
                                'Dịch vụ chuyên nghiệp - ' || extra_service_names[1 + ((i + j) % 12)],
                                1000000 + (j * 200000),
                                extra_service_status_id,
                                new_dancer_id, NOW(), NOW());
                    END LOOP;

                -- Create profile
                INSERT INTO dancer_profile(dancer_id, created_at, updated_at)
                VALUES (new_dancer_id, NOW(), NOW())
                RETURNING id INTO profile_id;

                -- Profiles videos
                FOR j IN 1..(1 + (i % 2))
                    LOOP
                        INSERT INTO dancer_profile_videos (profile_id, video_url)
                        VALUES (profile_id, video_urls[j]);
                    END LOOP;

                -- Profile images (1-2)
                FOR j IN 1..(1 + (i % 2))
                    LOOP
                        INSERT INTO dancer_profile_images (profile_id, image_url)
                        VALUES (profile_id, image_urls[j]);
                    END LOOP;

                -- Profile achievements (2-3)
                FOR j IN 1..(2 + (i % 2))
                    LOOP
                        INSERT INTO dancer_profile_achievements (profile_id, achievement)
                        VALUES (profile_id, achievement_examples[1 + ((i + j) % 12)]);
                    END LOOP;

                FOR j IN 1..(2 + (i % 2))
                    LOOP
                        INSERT INTO dancer_experiences (profile_id, experience_index, title, subject, years,
                                                        created_at, updated_at)
                        VALUES (profile_id,
                                j - 1,
                                exp_titles[1 + ((i + j) % 12)],
                                exp_subjects[1 + ((i + j) % 16)],
                                exp_years[1 + ((i + j) % 12)],
                                NOW(), NOW());
                    END LOOP;

                -- Performances (1-2 per)
                FOR j IN 1..(1 + (i % 2))
                    LOOP
                        INSERT INTO performance (description, purpose, status_id, dancer_id, created_at,
                                                 updated_at)
                        VALUES ('Sample performance ' || j || ' by ' || dancer_names[i],
                                'Showcase dancer skills',
                                active_status_id,
                                new_dancer_id, NOW(), NOW())
                        RETURNING id INTO performance_id;

                        -- Performance videos/images
                        INSERT INTO performance_videos (performance_id, video_url)
                        VALUES (performance_id, video_urls[j]);

                        INSERT INTO performance_images (performance_id, image_url)
                        VALUES (performance_id, image_urls[j]);
                    END LOOP;

                -- Create team members (CrewDanceGroup) for each dancer
                -- Each dancer gets team_size number of members
                member_count := 8 + (i % 5); -- matches team_size formula
                FOR j IN 1..member_count
                    LOOP
                        INSERT INTO crew_dance_group (dancer_id, dancer_name, sex, description, status_id, booking_id,
                                                      created_at, updated_at)
                        VALUES (new_dancer_id,
                                member_last_names[1 + ((i + j) % 10)] || ' ' || member_first_names[1 + ((i + j) % 20)],
                                (j % 2 = 0), -- alternating gender
                                member_descriptions[1 + ((i + j) % 8)],
                                crew_member_status_id,
                                NULL, -- no booking yet, this is the original member
                                NOW(), NOW());
                    END LOOP;

                RAISE NOTICE 'Created dancer %: % (id = %) with % team members', i, dancer_names[i], new_dancer_id, member_count;
            END LOOP;

        RAISE NOTICE 'ĐÃ TẠO/XỬ LÝ XONG 12 DANCER HOÀN CHỈNH!';
    END
$$;

DO
$$
    DECLARE
        base_subscription_id        BIGINT;
        active_status_id            BIGINT := (SELECT id
                                               FROM status
                                               WHERE status_name = 'SUBSCRIPTION_ACTIVE');
        subscription_count          INT;
        user_sub_count              INT;
        user_subscription_status_id BIGINT := (SELECT id
                                               FROM status
                                               WHERE status_name = 'USER_SUBSCRIPTION_ACTIVE');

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
        WHERE r.name = 'DANCER';

        IF user_sub_count > 0 THEN
            RAISE NOTICE 'User subscriptions for DANCER already exist, skipping assignment.';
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
               TRUE
        FROM users u
                 JOIN users_roles ur ON u.id = ur.user_id
                 JOIN role r ON ur.role_id = r.id
        WHERE r.name = 'DANCER';

        RAISE NOTICE 'Assigned BASE subscription to all DANCER.';
    END
$$;
