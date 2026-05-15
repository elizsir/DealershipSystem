--changeset elizsir:19
ALTER TABLE assembly_stock_orders
    ADD COLUMN stock_manager_id UUID NOT NULL;

--changeset elizsir:20
ALTER TABLE assembly_production_orders
    ADD COLUMN stock_manager_id UUID NOT NULL;