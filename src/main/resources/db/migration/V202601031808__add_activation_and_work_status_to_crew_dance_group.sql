-- Migration: Add activation_status_id and work_status_id to crew_dance_group table
-- Purpose: Separate crew member status into activation status (ACTIVATED/DEACTIVATED) and work status (AVAILABLE/BUSY/FULL)
-- Date: 2026-01-03
-- Related: Implementation of "Phương án 2" for crew status management

-- ============================================================
-- STEP 1: Insert new statuses into status table (if not exists)
-- ============================================================

-- Activation Statuses
DO $$
BEGIN
    -- DANCE_CREW_ACTIVATED
    IF NOT EXISTS (SELECT 1 FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_ACTIVATED') THEN
        INSERT INTO status (status_type, status_name, description, active, created_at, updated_at)
        VALUES ('DANCE', 'DANCE_CREW_ACTIVATED', 'Đã kích hoạt - Có thể tham gia booking', true, NOW(), NOW());
        RAISE NOTICE 'Inserted status: DANCE_CREW_ACTIVATED';
    END IF;

    -- DANCE_CREW_DEACTIVATED
    IF NOT EXISTS (SELECT 1 FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_DEACTIVATED') THEN
        INSERT INTO status (status_type, status_name, description, active, created_at, updated_at)
        VALUES ('DANCE', 'DANCE_CREW_DEACTIVATED', 'Chưa kích hoạt - Không tham gia booking', true, NOW(), NOW());
        RAISE NOTICE 'Inserted status: DANCE_CREW_DEACTIVATED';
    END IF;
END $$;

-- Work Statuses
DO $$
BEGIN
    -- DANCE_CREW_AVAILABLE
    IF NOT EXISTS (SELECT 1 FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_AVAILABLE') THEN
        INSERT INTO status (status_type, status_name, description, active, created_at, updated_at)
        VALUES ('DANCE', 'DANCE_CREW_AVAILABLE', 'Đang rảnh (0 booking)', true, NOW(), NOW());
        RAISE NOTICE 'Inserted status: DANCE_CREW_AVAILABLE';
    END IF;

    -- DANCE_CREW_BUSY
    IF NOT EXISTS (SELECT 1 FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_BUSY') THEN
        INSERT INTO status (status_type, status_name, description, active, created_at, updated_at)
        VALUES ('DANCE', 'DANCE_CREW_BUSY', 'Đang bận (1-2 booking)', true, NOW(), NOW());
        RAISE NOTICE 'Inserted status: DANCE_CREW_BUSY';
    END IF;

    -- DANCE_CREW_FULL
    IF NOT EXISTS (SELECT 1 FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_FULL') THEN
        INSERT INTO status (status_type, status_name, description, active, created_at, updated_at)
        VALUES ('DANCE', 'DANCE_CREW_FULL', 'Đầy tải (>= 3 booking)', true, NOW(), NOW());
        RAISE NOTICE 'Inserted status: DANCE_CREW_FULL';
    END IF;
END $$;

-- ============================================================
-- STEP 2: Add new columns to crew_dance_group table
-- ============================================================

-- Add activation_status_id column
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'crew_dance_group' AND column_name = 'activation_status_id'
    ) THEN
        ALTER TABLE crew_dance_group ADD COLUMN activation_status_id BIGINT;
        RAISE NOTICE 'Added column: activation_status_id';
    ELSE
        RAISE NOTICE 'Column activation_status_id already exists';
    END IF;
END $$;

-- Add work_status_id column
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'crew_dance_group' AND column_name = 'work_status_id'
    ) THEN
        ALTER TABLE crew_dance_group ADD COLUMN work_status_id BIGINT;
        RAISE NOTICE 'Added column: work_status_id';
    ELSE
        RAISE NOTICE 'Column work_status_id already exists';
    END IF;
END $$;

-- ============================================================
-- STEP 3: Migrate existing data from status_id to new fields
-- ============================================================

DO $$
DECLARE
    activated_status_id BIGINT;
    deactivated_status_id BIGINT;
    available_status_id BIGINT;
    busy_status_id BIGINT;
    full_status_id BIGINT;
    crew_record RECORD;
    active_booking_count BIGINT;
BEGIN
    -- Get status IDs
    SELECT id INTO activated_status_id FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_ACTIVATED';
    SELECT id INTO deactivated_status_id FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_DEACTIVATED';
    SELECT id INTO available_status_id FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_AVAILABLE';
    SELECT id INTO busy_status_id FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_BUSY';
    SELECT id INTO full_status_id FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_FULL';

    -- Migrate each crew member
    FOR crew_record IN 
        SELECT cdg.id, cdg.status_id, s.status_name as old_status_name
        FROM crew_dance_group cdg
        LEFT JOIN status s ON cdg.status_id = s.id
        WHERE cdg.activation_status_id IS NULL OR cdg.work_status_id IS NULL
    LOOP
        -- Determine activation status based on old status
        IF crew_record.old_status_name IN ('DANCE_CREW_ACTIVE', 'DANCE_CREW_WORK') THEN
            -- Old active/work status → ACTIVATED
            UPDATE crew_dance_group 
            SET activation_status_id = activated_status_id
            WHERE id = crew_record.id;
        ELSIF crew_record.old_status_name = 'DANCE_CREW_INACTIVE' THEN
            -- Old inactive status → DEACTIVATED
            UPDATE crew_dance_group 
            SET activation_status_id = deactivated_status_id
            WHERE id = crew_record.id;
        ELSE
            -- Unknown status → Default to ACTIVATED
            UPDATE crew_dance_group 
            SET activation_status_id = activated_status_id
            WHERE id = crew_record.id;
            RAISE NOTICE 'Unknown status "%" for crew ID %, defaulting to ACTIVATED', crew_record.old_status_name, crew_record.id;
        END IF;

        -- Count active bookings for this crew member
        -- Active booking statuses: BOOKING_ACTIVATE, BOOKING_IN_PROGRESS, BOOKING_WORK_DONE
        SELECT COUNT(*) INTO active_booking_count
        FROM booking_crew_assignment bca
        INNER JOIN booking b ON bca.booking_id = b.id
        INNER JOIN status bs ON b.status_id = bs.id
        WHERE bca.crew_id = crew_record.id
        AND bs.status_name IN ('BOOKING_ACTIVATE', 'BOOKING_IN_PROGRESS', 'BOOKING_WORK_DONE');

        -- Determine work status based on active booking count
        IF active_booking_count = 0 THEN
            UPDATE crew_dance_group 
            SET work_status_id = available_status_id
            WHERE id = crew_record.id;
        ELSIF active_booking_count < 3 THEN
            UPDATE crew_dance_group 
            SET work_status_id = busy_status_id
            WHERE id = crew_record.id;
        ELSE
            UPDATE crew_dance_group 
            SET work_status_id = full_status_id
            WHERE id = crew_record.id;
        END IF;

        RAISE NOTICE 'Migrated crew ID %: activation_status_id = %, work_status_id = % (active bookings: %)', 
            crew_record.id, 
            (SELECT activation_status_id FROM crew_dance_group WHERE id = crew_record.id),
            (SELECT work_status_id FROM crew_dance_group WHERE id = crew_record.id),
            active_booking_count;
    END LOOP;

    -- Set default values for any remaining NULL values
    UPDATE crew_dance_group 
    SET activation_status_id = COALESCE(activation_status_id, activated_status_id)
    WHERE activation_status_id IS NULL;

    UPDATE crew_dance_group 
    SET work_status_id = COALESCE(work_status_id, available_status_id)
    WHERE work_status_id IS NULL;

    RAISE NOTICE 'Data migration completed';
END $$;

-- ============================================================
-- STEP 4: Add NOT NULL constraints and foreign keys
-- ============================================================

-- Make activation_status_id NOT NULL
DO $$
BEGIN
    -- First ensure all rows have values
    UPDATE crew_dance_group 
    SET activation_status_id = (SELECT id FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_ACTIVATED')
    WHERE activation_status_id IS NULL;

    -- Then add NOT NULL constraint
    ALTER TABLE crew_dance_group 
    ALTER COLUMN activation_status_id SET NOT NULL;
    
    RAISE NOTICE 'Set activation_status_id to NOT NULL';
END $$;

-- Make work_status_id NOT NULL
DO $$
BEGIN
    -- First ensure all rows have values
    UPDATE crew_dance_group 
    SET work_status_id = (SELECT id FROM status WHERE status_type = 'DANCE' AND status_name = 'DANCE_CREW_AVAILABLE')
    WHERE work_status_id IS NULL;

    -- Then add NOT NULL constraint
    ALTER TABLE crew_dance_group 
    ALTER COLUMN work_status_id SET NOT NULL;
    
    RAISE NOTICE 'Set work_status_id to NOT NULL';
END $$;

-- Add foreign key constraint for activation_status_id
DO $$
DECLARE
    constraint_exists BOOLEAN;
BEGIN
    SELECT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE table_name = 'crew_dance_group' 
        AND constraint_name = 'fk_crew_dance_group_activation_status'
    ) INTO constraint_exists;

    IF NOT constraint_exists THEN
        ALTER TABLE crew_dance_group
        ADD CONSTRAINT fk_crew_dance_group_activation_status
            FOREIGN KEY (activation_status_id)
            REFERENCES status (id);
        RAISE NOTICE 'Added FK constraint: fk_crew_dance_group_activation_status';
    ELSE
        RAISE NOTICE 'FK constraint fk_crew_dance_group_activation_status already exists';
    END IF;
END $$;

-- Add foreign key constraint for work_status_id
DO $$
DECLARE
    constraint_exists BOOLEAN;
BEGIN
    SELECT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE table_name = 'crew_dance_group' 
        AND constraint_name = 'fk_crew_dance_group_work_status'
    ) INTO constraint_exists;

    IF NOT constraint_exists THEN
        ALTER TABLE crew_dance_group
        ADD CONSTRAINT fk_crew_dance_group_work_status
            FOREIGN KEY (work_status_id)
            REFERENCES status (id);
        RAISE NOTICE 'Added FK constraint: fk_crew_dance_group_work_status';
    ELSE
        RAISE NOTICE 'FK constraint fk_crew_dance_group_work_status already exists';
    END IF;
END $$;

-- ============================================================
-- STEP 5: Create indexes for better query performance
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_crew_dance_group_activation_status_id 
    ON crew_dance_group(activation_status_id);

CREATE INDEX IF NOT EXISTS idx_crew_dance_group_work_status_id 
    ON crew_dance_group(work_status_id);

-- ============================================================
-- STEP 6: Add comments for documentation
-- ============================================================

COMMENT ON COLUMN crew_dance_group.activation_status_id IS 'Activation status: DANCE_CREW_ACTIVATED (can participate in bookings) or DANCE_CREW_DEACTIVATED (cannot participate)';
COMMENT ON COLUMN crew_dance_group.work_status_id IS 'Work status: DANCE_CREW_AVAILABLE (0 booking), DANCE_CREW_BUSY (1-2 bookings), or DANCE_CREW_FULL (>= 3 bookings)';

-- ============================================================
-- Migration Summary
-- ============================================================
-- ✅ Inserted new statuses: DANCE_CREW_ACTIVATED, DANCE_CREW_DEACTIVATED, DANCE_CREW_AVAILABLE, DANCE_CREW_BUSY, DANCE_CREW_FULL
-- ✅ Added columns: activation_status_id, work_status_id
-- ✅ Migrated existing data from status_id to new fields based on:
--    - Old status name (DANCE_CREW_ACTIVE → ACTIVATED, DANCE_CREW_INACTIVE → DEACTIVATED)
--    - Active booking count (0 → AVAILABLE, 1-2 → BUSY, >=3 → FULL)
-- ✅ Added NOT NULL constraints
-- ✅ Added foreign key constraints
-- ✅ Created indexes for performance
-- ✅ Added documentation comments
--
-- Note: The old status_id column is kept for backward compatibility but should not be used in new code.
--       New code should use activation_status_id and work_status_id instead.

