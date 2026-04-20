-- liquibase formatted sql

-- changeset elizsir:10 splitStatements:false endDelimiter:""
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_orders_user') THEN
        ALTER TABLE orders DROP CONSTRAINT fk_orders_user;
    END IF;

    IF EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_orders_manager') THEN
        ALTER TABLE orders DROP CONSTRAINT fk_orders_manager;
    END IF;

    IF EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_test_drive_user') THEN
        ALTER TABLE test_drive_requests DROP CONSTRAINT fk_test_drive_user;
    END IF;



    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'users') THEN
        DROP TABLE users;
    END IF;
END $$;