DO
$$
    DECLARE
        v_count INTEGER;
    BEGIN
        SELECT COUNT(*) INTO v_count FROM student_level;
        IF v_count = 0 THEN
            insert into student_level (created_at, updated_at, name, description, is_active)
            values  (now(), now(), 'BEGINNER', 'Học viên chưa biết gì', true),
                    ( now(), now(), 'BASIC', 'Đã nắm một số động tác cơ bản', true),
                    ( now(), now(), 'ADVANCED', 'Trình độ cao, có thể biểu diễn/thi đấu', true),
                    ( now(), now(), 'PROFESSIONAL', 'Chuyên nghiệp, nhiều kinh nghiệm sân khấu', true);
        end if;

    END;
$$;
END
