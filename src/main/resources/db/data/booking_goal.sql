DO
$$
    DECLARE
        v_count INT;
    BEGIN
        SELECT COUNT(*) INTO v_count FROM booking_goal;

        IF v_count = 0 THEN
            INSERT INTO booking_goal
            (created_at, updated_at, name, description, provider_type, is_active)
            VALUES
                (now(), now(), 'EVENT_CHOREOGRAPHY', 'Dựng bài cho sự kiện', 'CHOREOGRAPHER', true),
                (now(), now(), 'BASIC_ADVANCED_LEARNING', 'Học nhảy cơ bản/nâng cao', 'CHOREOGRAPHER', true),
                (now(), now(), 'COMPETITION_TRAINING', 'Luyện tập cho cuộc thi', 'CHOREOGRAPHER', true),
                (now(), now(), 'MV_CHOREOGRAPHY', 'Dựng bài cho MV/Video', 'CHOREOGRAPHER', true),
                ( now(), now(), 'WEDDING_CHOREOGRAPHY', 'Dựng bài cho tiệc cưới', 'CHOREOGRAPHER', true),
                ( now(), now(), 'PERFORMANCE_PREPARATION', 'Chuẩn bị biểu diễn', 'CHOREOGRAPHER', true),
                ( now(), now(), 'WEDDING_PERFORMANCE', 'Biểu diễn tại tiệc cưới', 'DANCER', true),
                ( now(), now(), 'BATTLE_COMPETITION', 'Nhảy đối kháng / Thi đấu', 'DANCER', true),
                ( now(), now(), 'EVENT_PERFORMANCE', 'Biểu diễn sự kiện', 'DANCER', true),
                ( now(), now(), 'MV_VIDEO', 'Quay MV / Video', 'DANCER', true),
                ( now(), now(), 'BACKUP_DANCER', 'Nhảy phụ họa cho ca sĩ chính', 'DANCER', true),
                ( now(), now(), 'INTERACTIVE_DANCE', 'Hoạt náo / Giao lưu tại club', 'DANCER', true);
        END IF;
    END
$$;
