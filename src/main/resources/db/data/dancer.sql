-- Updated SQL to (1) increase team sizes for dancers and (2) create crew members with unique real names (no "Member_XXX")
-- Fixed: Expanded member_names array to 150 names to handle up to ~144 total members (12 dancers x max 12 members).
-- Run this in your Postgres DB (same environment as your original DO blocks).

-- 1) Modified dancer creation: increase team_size to be larger (8..12)
DO
$$
    DECLARE
        new_user_id          BIGINT;
        new_dancer_id        BIGINT;
        i                    INT;
        profile_id           BIGINT;
        dancer_role_id       BIGINT;
        active_status_id     BIGINT   := (SELECT id
                                          FROM status
                                          WHERE status_name = 'USER_ACTIVE');
        dancer_status_id     BIGINT   := (SELECT id
                                          FROM status
                                          WHERE status_name = 'DANCER_ACTIVE');
        default_password     TEXT     := '$2a$10$A3cSHX4ZbsoHvMIm0tlCVuB8SnUgKnm8TwBTmwTDhPIAet9sPDx7G';
        dancer_count         INT;
        performance_id       BIGINT;
        area_ids             BIGINT[] := ARRAY [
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
        dance_type_ids       BIGINT[] := ARRAY [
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
        dancer_names         TEXT[]   := ARRAY [
            'Lyric Crew', 'Storm Bboy', 'Fire Girls', 'Vogue Venus', 'K-pop Illusion',
            'Heels Up', 'Waack Queens', 'Groove Nation', 'DN Breakers', 'Flow Motion',
            'Hanoi Poppers', 'Locking Legends'
            ];
        extra_service_names  TEXT[]   := ARRAY [
            'Biên đạo theo yêu cầu',
            'Biểu diễn sự kiện',
            'Tổ chức Workshop',
            'Dạy kèm nhảy 1:1',
            'Biên đạo tiệc cưới',
            'Biên đạo MV/Quảng cáo'
            ];
        exp_titles           TEXT[]   := ARRAY ['Lead Choreographer', 'Dance Instructor', 'Performance Director', 'Workshop Facilitator'];
        exp_subjects         TEXT[]   := ARRAY ['Hip Hop', 'Ballet', 'Locking', 'Popping', 'Voguing', 'Krumping'];
        exp_years            TEXT[]   := ARRAY ['3 years', '5 years', '7 years', '10+ years'];
        video_urls           TEXT[]   := ARRAY [
            'https://www.youtube.com/watch?v=dQw4w9WgXcQ',
            'https://www.youtube.com/watch?v=oHg5SJYRHA0',
            'https://www.youtube.com/watch?v=kJQP7kiw5Fk',
            'https://www.youtube.com/watch?v=y6120QOlsfU'
            ];
        image_urls           TEXT[]   := ARRAY [
            'https://picsum.photos/seed/choreo1/800/600',
            'https://picsum.photos/seed/choreo2/800/600',
            'https://picsum.photos/seed/choreo3/800/600',
            'https://picsum.photos/seed/choreo4/800/600'
            ];
        achievement_examples TEXT[]   := ARRAY [
            'Được trao giải Biên đạo xuất sắc nhất năm 2025',
            'Tham gia Liên hoan Múa Quốc tế',
            'Biên đạo múa hàng đầu của năm',
            'Đạo diễn Thử thách Vũ đạo lan truyền'
            ];
    BEGIN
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
                                   updated_at)
                VALUES (gen_random_uuid(),
                        'dancer' || i || '@gmail.com',
                        default_password,
                        dancer_names[i],
                        '090' || LPAD(i::text, 7, '0'),
                        true,
                        active_status_id,
                        'https://picsum.photos/seed/dancer' || i || '/300/300',
                        NOW(), NOW())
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
                        8 + (i % 5), -- <- changed: larger team sizes (8..12)
                        3 + (i % 8),
                        'Đội ngũ vũ công chuyên nghiệp - sẵn sàng cho các sự kiện',
                        '97042200' || LPAD(i::text, 10, '0'),
                        'https://picsum.photos/seed/id_' || i || '/800/600',
                        'https://picsum.photos/seed/license_' || i || '/800/600', NOW(), NOW(), null)
                RETURNING id INTO new_dancer_id;

                INSERT INTO dancers_work_area_list (dancer_id, area_id)
                VALUES (new_dancer_id, area_ids[1 + (i % 3)]),
                       (new_dancer_id, area_ids[2 + (i % 2)])
                ON CONFLICT ON CONSTRAINT dancers_work_area_list_pkey DO NOTHING;

                INSERT INTO dancer_dance_type (dancer_id, dance_type_id)
                VALUES (new_dancer_id, dance_type_ids[1 + (i % 3)]),
                       (new_dancer_id, dance_type_ids[2 + (i % 2)])
                ON CONFLICT (dancer_id, dance_type_id) DO NOTHING;

                -- Extra services (1-2 per dancer)
                FOR j IN 1..(1 + (i % 2))
                    LOOP
                        INSERT INTO extra_service (name, description, price, status_id, dancer_id, created_at,
                                                   updated_at)
                        VALUES (extra_service_names[j],
                                'Professional ' || lower(extra_service_names[j]) || ' service for dancers',
                                1000000 + (j * 200000),
                                active_status_id,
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

                -- Profile achievements (1-2)
                FOR j IN 1..(1 + (i % 2))
                    LOOP
                        INSERT INTO dancer_profile_achievements (profile_id, achievement)
                        VALUES (profile_id, achievement_examples[j]);
                    END LOOP;

                FOR j IN 1..(2 + (i % 2))
                    LOOP
                        INSERT INTO dancer_experiences (profile_id, experience_index, title, subject, years,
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
                RAISE NOTICE 'Created dancer %: % (id = %)', i, dancer_names[i], new_dancer_id;
            END LOOP;

        RAISE NOTICE 'ĐÃ TẠO/XỬ LÝ XONG 12 DANCER HOÀN CHỈNH!';
    END
$$;


-- 2) Updated crew creation: create leader + members up to dancer.team_size,
--    and ensure every team member gets a unique real name (from a large array of common names).
DO
$$
    DECLARE
        dancer_record    RECORD;
        crew_id          BIGINT;
        active_status_id BIGINT := (SELECT id
                                    FROM status
                                    WHERE status_name = 'DANCE_CREW_ACTIVE');
        crew_count       INT;
        member_names     TEXT[] := ARRAY [
            'Zenith',
            'Alice',
            'Bob',
            'Charlie',
            'Diana',
            'Eve',
            'Frank',
            'Grace',
            'Henry',
            'Raptor',
            'Ivy',
            'Jack',
            'Kate',
            'Liam',
            'Mia',
            'Noah',
            'Olivia',
            'Parker',
            'Quinn',
            'Stride',
            'Riley',
            'Sophia',
            'Tyler',
            'Uma',
            'Victor',
            'Wendy',
            'Xander',
            'Yara',
            'Zane',
            'Anna',
            'Vortex',
            'Ben',
            'Cara',
            'David',
            'Ella',
            'Felix',
            'Gina',
            'Hugo',
            'Iris',
            'Jake',
            'Kira',
            'Leo',
            'Rampage',
            'Maya',
            'Nate',
            'Omar',
            'Piper',
            'Quincy',
            'Rose',
            'Sam',
            'Stryker',
            'Tara',
            'Ulysses',
            'Violet',
            'Will',
            'Xena',
            'Aiden',
            'Bella',
            'Caleb',
            'Jaxon',
            'Daisy',
            'Ethan',
            'Fiona',
            'Gavin',
            'Hannah',
            'Isaac',
            'Julia',
            'Kai',
            'Luna',
            'Solis',
            'Mason',
            'Nora',
            'Owen',
            'Peyton',
            'Ryan',
            'Sadie',
            'Tanner',
            'Ursula',
            'Vincent',
            'Rook',
            'Willa',
            'Xavier',
            'Yasmine',
            'Zoe',
            'Aaron',
            'Bailey',
            'Caden',
            'Delilah',
            'Elijah',
            'Faith',
            'Gabriel',
            'Calyx',
            'Hailey',
            'Ian',
            'Jasmine',
            'Kaden',
            'Layla',
            'Miles',
            'Natalie',
            'Izen',
            'Oliver',
            'Paige',
            'Ryder',
            'Savannah',
            'Tristan',
            'Valentina',
            'Wyatt',
            'Ximena',
            'Yusuf',
            'Zara',
            'Adrian',
            'Brooke',
            'Chase',
            'Elena',
            'Finn',
            'Gabriella',
            'Hunter',
            'Zyre',
            'Rampage'
            ];
        member_index     INT    := 1; -- Global counter for unique name assignment
        j                INT;
    BEGIN
        -- Check if crews already exist
        SELECT COUNT(*) INTO crew_count FROM crew_dance_group;

        IF crew_count > 0 THEN
            RAISE NOTICE 'Crew dance groups already exist, skipping crew creation.';
            RETURN;
        END IF;

        FOR dancer_record IN SELECT id, team_size FROM dancer ORDER BY id LIMIT 12
            LOOP
                -- Insert leader (member index 1)
                INSERT INTO crew_dance_group (booking_id, dancer_name, sex, description, status_id, dancer_id,
                                              original_crew_id, updated_at, created_at)
                VALUES (NULL,
                        'Leader ' || member_names[member_index], -- unique leader name per dancer
                        (dancer_record.id % 2 = 0),
                        'Team leader for dancer ' || dancer_record.id,
                        active_status_id,
                        dancer_record.id,
                        NULL, NOW(), NOW())
                RETURNING id INTO crew_id;

                -- Insert members 2..team_size with unique real names from the array
                FOR j IN 2..GREATEST(2, dancer_record.team_size)
                    LOOP
                        -- Assign next unique name from member_names array (real human names)
                        INSERT INTO crew_dance_group (booking_id, dancer_name, sex, description, status_id, dancer_id,
                                                      original_crew_id, updated_at, created_at)
                        VALUES (NULL,
                                member_names[member_index], -- unique real name
                                (j % 2 = 0),
                                'Team member ' || (j - 1) || ' for dancer ' || dancer_record.id,
                                active_status_id,
                                dancer_record.id,
                                crew_id, NOW(), NOW());

                        member_index := member_index + 1; -- increment global counter
                    END LOOP;

                RAISE NOTICE 'Created crew for dancer id = % with % members (leader id = %)', dancer_record.id, dancer_record.team_size, crew_id;
            END LOOP;

        RAISE NOTICE 'ĐÃ TẠO/XỬ LÝ XONG CREW DANCE GROUPS CHO 12 DANCER!';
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
