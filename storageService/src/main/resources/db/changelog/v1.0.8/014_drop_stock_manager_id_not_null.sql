--changeset elizsir:23
ALTER TABLE assembly_production_orders
    ALTER COLUMN stock_manager_id DROP NOT NULL;