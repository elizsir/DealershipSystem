--liquibase formatted sql

--changeset elizsir:1
CREATE TABLE IF NOT EXISTS stock_orders(
    id UUID NOT NULL PRIMARY KEY,
    client_id UUID NOT NULL,
    car_shop_manager_id UUID,
    car_id UUID NOT NULL,
    order_state VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    is_deleted BOOL DEFAULT FALSE
    );

CREATE TABLE IF NOT EXISTS production_orders(
                                           id UUID NOT NULL PRIMARY KEY,
                                           client_id UUID NOT NULL,
                                           car_shop_manager_id UUID,
                                           car_model_id UUID NOT NULL,
                                           wheels_id UUID NOT NULL,
                                           transmission_id UUID NOT NULL,
                                           rudder_id UUID NOT NULL,
                                           interior_id UUID NOT NULL,
    order_state VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    is_deleted BOOL DEFAULT FALSE
    );

--changeset elizsir:3
CREATE TABLE IF NOT EXISTS test_drive_requests(
                                                  id UUID NOT NULL PRIMARY KEY,
                                                  client_id UUID NOT NULL,
                                                  car_id UUID NOT NULL,
                                                  start_time TIMESTAMP NOT NULL,
                                                  created_at TIMESTAMP NOT NULL,
                                                  updated_at TIMESTAMP,
                                                  is_deleted BOOL DEFAULT FALSE
);