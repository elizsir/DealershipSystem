--changeset elizsir:13
ALTER TABLE assembly_stock_orders
DROP COLUMN source_order_id;

--changeset elizsir:14
ALTER TABLE assembly_production_orders
DROP COLUMN source_order_id;