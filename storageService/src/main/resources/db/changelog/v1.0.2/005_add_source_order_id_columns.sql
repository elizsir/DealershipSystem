--changeset elizsir:12
ALTER TABLE assembly_stock_orders
ADD COLUMN source_order_id VARCHAR(100) NOT NULL;

--changeset elizsir:13
ALTER TABLE assembly_production_orders
ADD COLUMN source_order_id VARCHAR(100) NOT NULL;