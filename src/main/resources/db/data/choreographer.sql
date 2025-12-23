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
        performed_status_id     BIGINT   := (SELECT id
                                             FROM status
                                             WHERE status_name = 'PERFORMANCE_ACTIVE');
        choreographer_status_id BIGINT   := (SELECT id
                                             FROM status
                                             WHERE status_name = 'CHOREOGRAPHER_ACTIVE');
        extra_service_status_id BIGINT   := (SELECT id
                                             FROM status
                                             WHERE status_name = 'GENERAL_TYPE_ACTIVE');
        default_password        TEXT     := '$2a$10$A3cSHX4ZbsoHvMIm0tlCVuB8SnUgKnm8TwBTmwTDhPIAet9sPDx7G';
        choreography_count      INT;
        -- Use first 4 areas from the database (safer approach)
        area_ids                BIGINT[];
        dance_type_ids          BIGINT[] :=  ARRAY [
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
             WHERE type = 'Popping'),
            (SELECT id
             FROM dance_type
             WHERE type = 'K-Pop'),
            (SELECT id
             FROM dance_type
             WHERE type = 'Breakdance'),
            (SELECT id
             FROM dance_type
             WHERE type = 'Popping'),
            (SELECT id
             FROM dance_type
             WHERE type = 'Dancehall'),
            (SELECT id
             FROM dance_type
             WHERE type = 'Jazz')
            ];
        choreographer_names     TEXT[]   := ARRAY [
            'Choreo Master', 'Dance Guru', 'Move Maker', 'Rhythm King', 'Groove Expert',
            'Beat Bender', 'Style Sage', 'Flow Creator', 'Sync Star', 'Tempo Titan',
            'Harmony Hero', 'Cadence Chief'
            ];
        exp_titles TEXT[] := ARRAY [
            'Giám đốc Sáng tạo',
            'Biên đạo Thương mại',
            'Chuyên gia Vũ đạo Cưới',
            'Huấn luyện viên Cặp đôi',
            'Tổng Đạo diễn Sân khấu',
            'Điều phối Biểu diễn',
            'Đấu thủ Chuyên nghiệp',
            'Cố vấn Văn hóa Đường phố',
            'Nghệ sĩ Múa Đương đại',
            'Biên kịch Múa',
            'Người tạo Xu hướng',
            'Nhà sáng tạo Nội dung Số',
            'Chuyên gia Sư phạm Múa',
            'Người ươm mầm Tài năng',
            'Nhà nghiên cứu Dân gian',
            'Cố vấn Văn hóa',
            'Chuyên gia Phong cách Biểu diễn',
            'Biên đạo Hình thể',
            'Đạo diễn Chuyển động',
            'Chuyên gia Ngôn ngữ Hình thể',
            'Huấn luyện viên Cấp cao',
            'Chuyên gia Wellness',
            'Giảng viên Vũ đạo',
            'Nhà phân tích Chuyển động'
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
            'https://youtu.be/gO5zd3gcNZY?si=K8s3ER3ZP82zW6rM',
            'https://youtu.be/K5EuK7wCqSQ?si=B0yi7XGpMBHE1YEf',
            'https://youtu.be/-u9FCmRxq0M?si=TLaQsD-Ejeg0LVrB',
            'https://youtu.be/OY8oS1SBpas?si=uxZzoOD6S9yXdpZj',
            'https://youtu.be/_m7J1kcsmcQ?si=IY-aUkeo1fIZoHIG',
            'https://youtu.be/SjEG3PPGbOA?si=MW1VM6KEyhEH5gZI'
            ];
        image_urls              TEXT[]   := ARRAY [
            'https://picsum.photos/seed/choreo1/800/600',
            'https://picsum.photos/seed/choreo2/800/600',
            'https://picsum.photos/seed/choreo3/800/600',
            'https://picsum.photos/seed/choreo4/800/600'
            ];
        achievement_examples    TEXT[]   := ARRAY [
            'Biên đạo cho MV Top 1 Trending YouTube',
            'Giải thưởng Vũ đạo xuất sắc nhất MAMA 2025',
            'Đã hướng dẫn thành công hơn 500 cặp đôi',
            'Được tạp chí Cưới vinh danh Dịch vụ tiêu biểu',
            'Tổng biên đạo Lễ khai mạc Đại hội Thể thao',
            'Đối tác vàng của các Agency sự kiện hàng đầu',
            'Vô địch giải đấu Red Bull Dance Your Style',
            'Giám khảo chuyên môn giải Hip-hop Quốc gia',
            'Nhận tài trợ Quỹ văn hóa cho dự án múa',
            'Tổ chức triển lãm nghệ thuật múa cá nhân',
            'Sáng tạo Challenge đạt 1 tỷ lượt xem',
            'Giải thưởng TikTok Master hạng mục Dance',
            'Huấn luyện viên Quán quân Tài năng nhí',
            'Nhận giải Cống hiến giáo dục nghệ thuật',
            'Nghệ nhân ưu tú bảo tồn điệu múa cổ',
            'Đại diện Việt Nam tại Festival Di sản',
            'Sáng lập cộng đồng High Heels lớn nhất VN',
            'Biên đạo phần thi hình thể Hoa hậu Hoàn vũ',
            'Đạo diễn chuyển động cho bìa tạp chí Vogue',
            'Cố vấn hình thể cho phim điện ảnh doanh thu cao',
            'Chứng chỉ Master Trainer quốc tế',
            'Người truyền cảm hứng Fitness của năm',
            'Thạc sĩ chuyên ngành Biên đạo múa',
            'Công bố công trình nghiên cứu về chuyển động học'
            ];
        extra_service_names     TEXT[]   := ARRAY [
            'Casting vũ công cho dự án',
            'Chỉ đạo diễn xuất trước ống kính',
            'Dàn dựng Intro/Ending điểm nhấn',
            'Tổng duyệt chương trình (Rehearsal Director)',
            'Dàn dựng sân khấu & Đội hình',
            'Thiết kế Visual LED tương tác nhảy',
            'Biên đạo MV/Quảng cáo',
            'Biên đạo tiệc cưới',
            'Giám sát chạy sân khấu (Stage Running)',
            'Phân tích chiến thuật Battle',
            'Biên đạo TikTok/Reels',
            'Huấn luyện nhóm nhảy',
            'Workshop cảm nhạc (Musicality)',
            'Tư vấn ý tưởng kịch bản (Concept)',
            'Hướng dẫn múa ngẫu hứng (Improvisation)',
            'Dàn dựng múa bóng/múa tương tác',
            'Tư vấn kịch bản bắt Trend',
            'Quay và Edit video nhảy ngắn',
            'Khai phá tiềm năng nhí',
            'Dàn dựng bài thi tài năng trường học',
            'Lớp kỹ năng mềm qua vũ đạo',
            'Hướng dẫn kỹ thuật đạo cụ dân tộc',
            'Cách tân động tác truyền thống',
            'Chỉnh dáng đi và tạo dáng (Posing)',
            'Quay Video Concept nghệ thuật',
            'Workshop giải phóng hình thể',
            'Tạo dáng chụp ảnh Lookbook',
            'Chỉ đạo chuyển động cho TVC/Diễn viên',
            'Huấn luyện ngôn ngữ cơ thể cho MC',
            'Thiết kế lộ trình tập giảm cân',
            'Tư vấn dinh dưỡng kèm tập nhảy',
            'Playlist nhạc tập luyện độc quyền',
            'Sửa lỗi kỹ thuật chuyên sâu (Correction)',
            'Đánh giá năng lực định kỳ',
            'Lớp bổ trợ thể lực vũ đạo'
            ];
    BEGIN
        -- Get first 4 available areas from the database
        SELECT ARRAY_AGG(id ORDER BY id) INTO area_ids FROM (SELECT id FROM area LIMIT 4) AS sub;
        IF area_ids IS NULL OR array_length(area_ids, 1) < 4 THEN
            RAISE NOTICE 'Warning: Less than 4 areas found in database, choreographers may have limited work areas.';
            -- Fallback: use whatever areas exist
            SELECT ARRAY_AGG(id ORDER BY id) INTO area_ids FROM (SELECT id FROM area LIMIT 10) AS sub;
        END IF;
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
                                   updated_at, gender, age)
                VALUES (gen_random_uuid(),
                        'choreographer' || i || '@gmail.com',
                        default_password,
                        choreographer_names[i],
                        '091' || LPAD(i::text, 7, '0'),
                        true,
                        active_status_id,
                        'https://picsum.photos/seed/choreo' || i || '/300/300',
                        NOW(), NOW(),
                        (i % 2 = 0),
                        20 + i)
                RETURNING id INTO new_user_id;

                -- Wallet + assign role
                INSERT INTO wallet (user_id, balance, updated_at, created_at) VALUES (new_user_id, 0, NOW(), NOW());
                INSERT INTO users_roles (user_id, role_id)
                VALUES (new_user_id, choreographer_role_id)
                ON CONFLICT (user_id, role_id) DO NOTHING;

                -- Create choreography
                INSERT INTO choreography (nick_name, about, price, year_experience, status_id, user_id, bank_account,
                                          identification_document, business_license, vector_synced, created_at,
                                          updated_at, identification_code, address)
                VALUES (choreographer_names[i],
                        'Professional choreographer specializing in creative dance routines and performances',
                        6000000 + (i * 300000),
                        4 + (i % 6),
                        choreographer_status_id,
                        new_user_id,
                        '97042200' || LPAD(i::text, 10, '0'),
                        'https://picsum.photos/seed/id_choreo_' || i || '/800/600',
                        'https://picsum.photos/seed/license_choreo_' || i || '/800/600',
                        NULL, NOW(), NOW(), LPAD((floor(random() * 1e12))::bigint::text, 12, '0'), '')
                RETURNING id INTO new_choreography_id;

                -- Areas (2 distinct per choreographer, only if areas exist)
                IF area_ids IS NOT NULL AND array_length(area_ids, 1) > 0 THEN
                    INSERT INTO area_choreographer_list (choreographer_id, area_id)
                    VALUES (new_choreography_id, area_ids[1 + (i % array_length(area_ids, 1))]),
                           (new_choreography_id, area_ids[1 + ((i + 1) % array_length(area_ids, 1))])
                    ON CONFLICT DO NOTHING;
                END IF;

                -- Dance types (2 distinct per)
                INSERT INTO choreographer_dance_type (choreography_id, dance_type_id)
                VALUES (new_choreography_id, dance_type_ids[1 + (i % 4)]),
                       (new_choreography_id, dance_type_ids[1 + ((i + 2) % 4)]);

                -- Extra services (2-3 per choreographer)
                FOR j IN 1..(2 + (i % 2))
                    LOOP
                        INSERT INTO extra_service (name, description, price, status_id, choreography_id, updated_at,
                                                   created_at)
                        VALUES (extra_service_names[1 + ((i + j) % 12)],
                                'Dịch vụ chuyên nghiệp - ' || extra_service_names[1 + ((i + j) % 12)],
                                1000000 + (j * 200000),
                                extra_service_status_id,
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

                -- Profile achievements (2-3)
                FOR j IN 1..(2 + (i % 2))
                    LOOP
                        INSERT INTO choreographer_profile_achievements (profile_id, achievement)
                        VALUES (profile_id, achievement_examples[1 + ((i + j) % 12)]);
                    END LOOP;

                -- Profile experiences (2-3)
                FOR j IN 1..(2 + (i % 2))
                    LOOP
                        INSERT INTO choreographer_experiences (profile_id, experience_index, title, subject, years,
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
                        INSERT INTO performance (description, purpose, status_id, choreographer_id, created_at,
                                                 updated_at)
                        VALUES ('Sample performance ' || j || ' by ' || choreographer_names[i],
                                'Showcase choreography skills',
                                performed_status_id,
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
               TRUE
        FROM users u
                 JOIN users_roles ur ON u.id = ur.user_id
                 JOIN role r ON ur.role_id = r.id
        WHERE r.name = 'CHOREOGRAPHY';

        RAISE NOTICE 'Assigned BASE subscription to all choreographers.';
    END
$$;
