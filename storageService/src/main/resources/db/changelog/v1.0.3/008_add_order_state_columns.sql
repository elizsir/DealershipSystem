--changeset elizsir:17
ALTER TABLE assembly_production_orders
    ADD COLUMN order_state VARCHAR(100) NOT NULL DEFAULT 'created';

--changeset elizsir:18
ALTER TABLE assembly_stock_orders
    ADD COLUMN order_state VARCHAR(100) NOT NULL DEFAULT 'created';