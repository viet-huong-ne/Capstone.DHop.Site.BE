DO
$$
    DECLARE
        new_user_id                        BIGINT;
        new_dancer_id                      BIGINT;
        i                                  INT;
        profile_id                         BIGINT;
        dancer_role_id                     BIGINT;
        performed_status_id                BIGINT   := (SELECT id
                                                        FROM status
                                                        WHERE status_name = 'PERFORMANCE_ACTIVE');
        active_status_id                   BIGINT   := (SELECT id
                                                        FROM status
                                                        WHERE status_name = 'USER_ACTIVE');
        dancer_status_id                   BIGINT   := (SELECT id
                                                        FROM status
                                                        WHERE status_name = 'DANCER_ACTIVE');
        extra_service_status_id            BIGINT   := (SELECT id
                                                        FROM status
                                                        WHERE status_name = 'GENERAL_TYPE_ACTIVE');
        default_password                   TEXT     := '$2a$10$A3cSHX4ZbsoHvMIm0tlCVuB8SnUgKnm8TwBTmwTDhPIAet9sPDx7G';
        dancer_count                       INT;
        performance_id                     BIGINT;
        -- Use first 4 areas from the database (safer approach)
        area_ids                           BIGINT[];
        dance_type_ids                     BIGINT[] := ARRAY [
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
        dancer_names                       TEXT[]   := ARRAY [
            'Lyric Crew', 'Storm Bboy', 'Fire Girls', 'Vogue Venus', 'K-pop Illusion',
            'Heels Up', 'Waack Queens', 'Groove Nation', 'DN Breakers', 'Flow Motion',
            'Hanoi Poppers', 'Locking Legends'
            ];
        extra_service_names                TEXT[]   := ARRAY [
            'Huấn luyện văn nghệ Year End Party',
            'Dàn dựng tiết mục ra mắt sản phẩm',
            'Hoạt náo đầu giờ',
            'Dàn dựng First Dance cho cô dâu chú rể',
            'Nhảy tương tác màn hình LED tiệc cưới',
            'Nhảy MV/Quảng cáo',
            'Quay và dựng video Random Dance',
            'Tổ chức K-Pop Random Dance Public',
            'Nhảy trong show thời trang',
            'Biểu diễn Battle đối kháng',
            'Biên đạo TikTok/Reels',
            'Dạy nhảy Breaking cho trẻ em',
            'Múa đương đại kết hợp kể chuyện (Storytelling)',
            'Workshop múa trị liệu (Dance Therapy)',
            'Biểu diễn múa bóng (Shadow Dance)',
            'Trại hè vũ đạo',
            'Tìm kiếm và đào tạo tài năng nhí',
            'Lớp nhảy kỹ năng cho bé',
            'Booking KOLs/Dancer quảng bá thương hiệu',
            'Livestream dạy nhảy theo trend',
            'Sáng tạo Challenge nhảy cho nhãn hàng',
            'Múa tương tác trống nước/trống hội',
            'Biểu diễn múa sen/múa quạt nghệ thuật',
            'Cho thuê cổ phục và đạo cụ múa',
            'Huấn luyện Cardio Dance giảm cân',
            'Sexy Dance đốt mỡ thừa',
            'Tổ chức Marathon nhảy tập thể',
            'Đào tạo dáng đi và thần thái Catwalk',
            'Dàn dựng đội hình mẫu trình diễn',
            'Chụp ảnh concept vũ đạo nghệ thuật',
            'Đêm nhạc Salsa/Bachata Social Night',
            'Dạy khiêu vũ cấp tốc',
            'Biểu diễn Latin Show chuyên nghiệp',
            'Cung cấp vũ công phụ họa (Backup Dancers)',
            'Dịch vụ Mix nhạc/Remix nhạc nhảy',
            'Tư vấn kịch bản chương trình nghệ thuật'
            ];
        exp_titles                         TEXT[]   := ARRAY [
            'Trưởng nhóm Biểu diễn',
            'Quản lý Dự án Sự kiện',
            'Chuyên viên Dàn dựng First Dance',
            'Điều phối Sân khấu Tiệc cưới',
            'Giám đốc Hình ảnh & Visual',
            'Quản lý Truyền thông Fanpage',
            'Đội trưởng Chuyên môn',
            'Huấn luyện viên Battle',
            'Biên kịch Múa',
            'Chỉ đạo Nghệ thuật',
            'Giáo viên Ươm mầm Tài năng',
            'Trợ giảng Lớp nhảy',
            'Nhà Sáng tạo Nội dung Nhảy',
            'Chuyên viên Dựng Video Xu hướng',
            'Quản lý Phục trang & Đạo cụ',
            'Cố vấn Văn hóa & Vũ đạo',
            'Huấn luyện viên Dance Fitness',
            'Chuyên gia Tư vấn Hình thể',
            'Huấn luyện viên Catwalk',
            'Đạo diễn Sân khấu Thời trang',
            'Người dẫn dắt Sàn nhảy',
            'Giáo viên Khiêu vũ Giao tiếp',
            'Kỹ thuật viên Âm nhạc',
            'Trưởng bộ phận Hậu cần'
            ];
        exp_subjects                       TEXT[]   := ARRAY [
            'Hip Hop', 'Ballet', 'Locking', 'Popping', 'Voguing', 'Krumping',
            'Contemporary', 'Jazz', 'Breaking', 'House', 'Waacking', 'Dancehall',
            'K-pop', 'Latin', 'Salsa', 'Tango'
            ];
        exp_years                          TEXT[]   := ARRAY [
            '1 year', '2 years', '3 years', '4 years', '5 years', '6 years',
            '7 years', '8 years', '9 years', '10+ years', '12+ years', '15+ years'
            ];
        video_urls                         TEXT[]   := ARRAY [
            'https://youtu.be/g_l-ps0Hrv4?si=w6xokj_msTmxJPGF',
            'https://youtu.be/l_hnizSzJA4?si=ZCWRJs1D_tymd-mY',
            'https://youtu.be/VOj_xsc-EBM?si=HWy3xGUnkrAPYmZP',
            'https://youtu.be/7zrqjb77QaE?si=BybSsKaG_NcyueDd',
            'https://youtu.be/y1iSjekaeKM?si=060RvSPzT_p1uHpi',
            'https://youtu.be/SjEG3PPGbOA?si=MW1VM6KEyhEH5gZI'
            ];
        image_urls                         TEXT[]   := ARRAY [
            'https://picsum.photos/seed/choreo1/800/600',
            'https://picsum.photos/seed/choreo2/800/600',
            'https://picsum.photos/seed/choreo3/800/600',
            'https://picsum.photos/seed/choreo4/800/600'
            ];
        achievement_examples               TEXT[]   := ARRAY [
            'Đối tác chiến lược của Top 10 tập đoàn lớn',
            'Đạo diễn Lễ khai mạc Festival Biển 2025',
            'Top 10 Dịch vụ Cưới được yêu thích nhất',
            'Biên đạo First Dance cho đám cưới người nổi tiếng',
            'Quán quân K-Pop Cover Contest toàn quốc',
            'Đại diện Việt Nam thi đấu K-Pop thế giới',
            'Vô địch giải đấu Street Dance Châu Á',
            'Giám khảo khách mời Street Dance Vietnam',
            'Huy chương Vàng Liên hoan Múa chuyên nghiệp',
            'Vở diễn cháy vé tại Nhà hát Lớn',
            'Trung tâm đào tạo Tài năng Nhí xuất sắc',
            'Huấn luyện viên đội tuyển nhí Quốc gia',
            'Creator của năm hạng mục Vũ đạo',
            'Sở hữu Video nhảy đạt 50 triệu view',
            'Bằng khen Bảo tồn Văn hóa Dân gian',
            'Biểu diễn phục vụ Hội nghị Cấp cao APEC',
            'Kỷ lục đồng diễn Zumba 1000 người',
            'Đại sứ thương hiệu Sportswear 2025',
            'Chỉ đạo Catwalk Tuần lễ Thời trang Quốc tế',
            'Đạo diễn hình ảnh cho Hoa hậu Hoàn vũ',
            'Cặp đôi Vô địch Salsa/Bachata Open',
            'Cúp Vàng Khiêu vũ Thể thao Quốc gia',
            'Nhà sản xuất Show vũ đạo xuất sắc',
            'Đơn vị cung ứng nhân sự nghệ thuật uy tín nhất'
            ];
        member_names                       TEXT[]   := ARRAY [
            -- Họ NGUYỄN (20)
            'Nguyễn Văn Minh', 'Nguyễn Đức Huy', 'Nguyễn Thùy Linh', 'Nguyễn Thu Trang', 'Nguyễn Đăng Khoa',
            'Nguyễn Phương Thảo', 'Nguyễn Minh Đức', 'Nguyễn Tuyết Mai', 'Nguyễn Anh Tuấn', 'Nguyễn Bảo Ngọc',
            'Nguyễn Hoàng Phúc', 'Nguyễn Ngọc Lan', 'Nguyễn Thanh Bình', 'Nguyễn Thu Hồng', 'Nguyễn Thái Sơn',
            'Nguyễn Hải Yến', 'Nguyễn Đăng Quang', 'Nguyễn Thanh Tâm', 'Nguyễn Mạnh Hùng', 'Nguyễn Thảo Vy',

            -- Họ TRẦN (20)
            'Trần Quang Minh', 'Trần Gia Huy', 'Trần Khánh Linh', 'Trần Đoan Trang', 'Trần Anh Khoa',
            'Trần Thanh Thảo', 'Trần Hữu Đức', 'Trần Ngọc Mai', 'Trần Minh Tuấn', 'Trần Kim Ngọc',
            'Trần Gia Phúc', 'Trần Phương Lan', 'Trần Hòa Bình', 'Trần Ánh Hồng', 'Trần Ngọc Sơn',
            'Trần Kim Yến', 'Trần Nhật Quang', 'Trần Minh Tâm', 'Trần Quốc Hùng', 'Trần Khánh Vy',

            -- Họ LÊ (20)
            'Lê Tuấn Minh', 'Lê Quốc Huy', 'Lê Mỹ Linh', 'Lê Huyền Trang', 'Lê Minh Khoa',
            'Lê Dạ Thảo', 'Lê Trọng Đức', 'Lê Thanh Mai', 'Lê Quốc Tuấn', 'Lê Bích Ngọc',
            'Lê Tấn Phúc', 'Lê Mai Lan', 'Lê Thái Bình', 'Lê Minh Hồng', 'Lê Thanh Sơn',
            'Lê Bảo Yến', 'Lê Minh Quang', 'Lê Thanh Tâm', 'Lê Việt Hùng', 'Lê Tường Vy',

            -- Họ PHẠM (20)
            'Phạm Nhật Minh', 'Phạm Bảo Huy', 'Phạm Trúc Linh', 'Phạm Quỳnh Trang', 'Phạm Đăng Khoa',
            'Phạm Như Thảo', 'Phạm Tiến Đức', 'Phạm Hoàng Mai', 'Phạm Anh Tuấn', 'Phạm Minh Ngọc',
            'Phạm Hữu Phúc', 'Phạm Ngọc Lan', 'Phạm Quý Bình', 'Phạm Thu Hồng', 'Phạm Hồng Sơn',
            'Phạm Phi Yến', 'Phạm Đăng Quang', 'Phạm Băng Tâm', 'Phạm Tiến Hùng', 'Phạm Lan Vy',

            -- Họ HOÀNG (20)
            'Hoàng Văn Minh', 'Hoàng Gia Huy', 'Hoàng Ngọc Linh', 'Hoàng Đài Trang', 'Hoàng Anh Khoa',
            'Hoàng Phương Thảo', 'Hoàng Việt Đức', 'Hoàng Tuyết Mai', 'Hoàng Minh Tuấn', 'Hoàng Lan Ngọc',
            'Hoàng Thiên Phúc', 'Hoàng Tuyết Lan', 'Hoàng Thanh Bình', 'Hoàng Ánh Hồng', 'Hoàng Thái Sơn',
            'Hoàng Nhã Yến', 'Hoàng Nhật Quang', 'Hoàng Mỹ Tâm', 'Hoàng Tuấn Hùng', 'Hoàng Thúy Vy',

            -- Họ VŨ (19 tên - để chốt tổng 119)
            'Vũ Đức Minh', 'Vũ Quang Huy', 'Vũ Diệu Linh', 'Vũ Thu Trang', 'Vũ Minh Khoa',
            'Vũ Thanh Thảo', 'Vũ Anh Đức', 'Vũ Xuân Mai', 'Vũ Thanh Tuấn', 'Vũ Bảo Ngọc',
            'Vũ Hoàng Phúc', 'Vũ Phương Lan', 'Vũ Thái Bình', 'Vũ Thu Hồng', 'Vũ Nam Sơn',
            'Vũ Hoàng Yến', 'Vũ Minh Quang', 'Vũ Thanh Tâm', 'Vũ Quốc Hùng'
            ];
        member_descriptions                TEXT[]   := ARRAY [
            'Vũ công chính, chuyên Hip Hop',
            'Vũ công phụ, chuyên Locking',
            'Lead dancer, chuyên Popping',
            'Vũ công freestyle, đa năng',
            'Vũ công chuyên biểu diễn sân khấu',
            'Vũ công backup, chuyên Ballet',
            'Vũ công chuyên biên đạo nhóm',
            'Vũ công chuyên solo performance'
            ];
        crew_member_status_id              BIGINT;
        member_count                       INT;
        work_status_id_crew_dance_group    INT      := (SELECT id
                                                        FROM status
                                                        WHERE id = 6);
        activation_status_crew_dance_group INT      := (SELECT id
                                                        FROM status
                                                        WHERE id = 4);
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
                    RAISE NOTICE 'User dancer %d already exists, skipping.', i;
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
                                    vector_synced, identification_code)
                VALUES (new_user_id, dancer_status_id,
                        dancer_names[i],
                        60000 + (i * 3000),
                        8 + (i % 5),
                        3 + (i % 8),
                        'Đội ngũ vũ công chuyên nghiệp - sẵn sàng cho các sự kiện',
                        '97042200' || LPAD(i::text, 10, '0'),
                        'https://picsum.photos/seed/id_' || i || '/800/600',
                        'https://picsum.photos/seed/license_' || i || '/800/600', NOW(), NOW(), null,
                        LPAD((floor(random() * 1e12))::bigint::text, 12, '0'))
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
                                10000 + (j * 2000),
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
                                performed_status_id,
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
                        INSERT INTO crew_dance_group (dancer_id, dancer_name, sex, description, status_id,
                                                      created_at, updated_at, work_status_id, activation_status_id)
                        VALUES (new_dancer_id,
                                member_names[1 + ((i + j) % 10)],
                                (j % 2 = 0), -- alternating gender
                                member_descriptions[1 + ((i + j) % 8)],
                                crew_member_status_id,
                                NOW(), NOW(), work_status_id_crew_dance_group, activation_status_crew_dance_group);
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
