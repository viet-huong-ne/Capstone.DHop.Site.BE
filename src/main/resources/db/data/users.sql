DO
$$
    DECLARE
        new_user_id      BIGINT;
        default_password TEXT := '$2a$10$A3cSHX4ZbsoHvMIm0tlCVuB8SnUgKnm8TwBTmwTDhPIAet9sPDx7G';
        active_status_id BIGINT;
        user_role_id     BIGINT;
        user_names       TEXT[] := ARRAY ['Nguyễn Văn An', 'Trần Thị Bình', 'Lê Hoàng Cường', 'Phạm Minh Dũng', 'Hoàng Thị Em'];
        i                INTEGER;
    BEGIN
        SELECT id INTO active_status_id FROM status WHERE status_name = 'USER_ACTIVE';
        IF active_status_id IS NULL THEN
            RAISE EXCEPTION 'Status USER_ACTIVE not found';
        END IF;

        SELECT id INTO user_role_id FROM role WHERE name = 'USER';
        IF user_role_id IS NULL THEN
            INSERT INTO role(name, created_at, updated_at)
            VALUES ('USER', NOW(), NOW())
            RETURNING id INTO user_role_id;
        END IF;

        FOR i IN 1..5 LOOP
                IF EXISTS (SELECT 1 FROM users WHERE email = 'user' || i || '@gmail.com') THEN
                    RAISE NOTICE 'User user%@gmail.com already exists, skipping.', i;
                    CONTINUE;
                END IF;

                INSERT INTO users (user_uuid, email, password, name, phone, active, status_id, avatar, gender, age,
                                   created_at, updated_at)
                VALUES (gen_random_uuid(),
                        'user' || i || '@gmail.com',
                        default_password,
                        user_names[i],
                        '091' || LPAD(i::text, 7, '0'),
                        true,
                        active_status_id,
                        'https://picsum.photos/seed/user' || i || '/300/300',
                        (i % 2 = 0),
                        20 + i,
                        NOW(), NOW())
                RETURNING id INTO new_user_id;

                IF i = 1 THEN
                    INSERT INTO wallet (user_id, balance, created_at, updated_at)
                    VALUES (new_user_id, 10000000, NOW(), NOW());
                ELSE
                    INSERT INTO wallet (user_id, balance, created_at, updated_at)
                    VALUES (new_user_id, 0, NOW(), NOW());
                END IF;

                INSERT INTO users_roles (user_id, role_id)
                VALUES (new_user_id, user_role_id)
                ON CONFLICT (user_id, role_id) DO NOTHING;

                RAISE NOTICE 'Created user: user%@gmail.com', i;
            END LOOP;
    END
$$;
