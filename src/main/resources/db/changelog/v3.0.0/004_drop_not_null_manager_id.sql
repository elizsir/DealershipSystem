-- liquibase formatted sql

-- changeset elizsir:11
ALTER TABLE orders ALTER COLUMN car_shop_manager_id DROP NOT NULL;