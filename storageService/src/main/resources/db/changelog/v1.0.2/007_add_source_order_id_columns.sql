--changeset elizsir:15
ALTER TABLE assembly_stock_orders
    ADD COLUMN source_order_id UUID NOT NULL;

--changeset elizsir:16
ALTER TABLE assembly_production_orders
    ADD COLUMN source_order_id UUID NOT NULL;