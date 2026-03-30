--liquibase formatted sql

--changeset elizsir:1
CREATE TABLE users(
    id UUID NOT NULL PRIMARY KEY ,
    name VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    is_deleted bool DEFAULT FALSE
);

--changeset elizsir:2
CREATE TABLE car_models(
    id UUID NOT NULL PRIMARY KEY,
    body VARCHAR(100) NOT NULL,
    power INT NOT NULL,
    engine_capacity INT NOT NULL,
    brand VARCHAR(100) NOT NULL ,
    model VARCHAR(100) NOT NULL ,
    wheels_id UUID NOT NULL,
    transmission_id UUID NOT NULL,
    rudder_id UUID NOT NULL,
    interior_id UUID NOT NULL,
    cost FLOAT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    is_deleted BOOL DEFAULT FALSE
);

--changeset elizsir:3
CREATE TABLE spare_parts(
    id UUID NOT NULL PRIMARY KEY,
    cost FLOAT NOT NULL,
    spare_part_category VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    is_deleted BOOL DEFAULT FALSE
);

--changeset elizsir:4
CREATE TABLE cars(
    id UUID NOT NULL PRIMARY KEY,
    car_model_id UUID NOT NULL,
    fuel VARCHAR(100) NOT NULL,
    vehicle_drive VARCHAR(100) NOT NULL,
    cost FLOAT NOT NULL,
    color VARCHAR(100) NOT NULL,
    wheels_id UUID NOT NULL,
    transmission_id UUID NOT NULL,
    rudder_id UUID NOT NULL,
    interior_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    is_deleted BOOL DEFAULT FALSE,
    target VARCHAR(100) NOT NULL
);

--changeset elizsir:5
CREATE TABLE orders(
    id UUID NOT NULL PRIMARY KEY,
    client_id UUID NOT NULL,
    car_shop_manager_id UUID NOT NULL,
    car_id UUID NOT NULL,
    target VARCHAR(100) NOT NULL,
    order_state VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    is_deleted BOOL DEFAULT FALSE
);

--changeset elizsir:6
CREATE TABLE spare_part_compatibility(
    spare_part_id UUID NOT NULL,
    car_model_id UUID NOT NULL
);

--changeset elizsir:7
CREATE TABLE test_drive_requests(
    id UUID NOT NULL PRIMARY KEY,
    client_id UUID NOT NULL,
    car_id UUID NOT NULL,
    start_time TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    is_deleted BOOL DEFAULT FALSE
);

ALTER TABLE cars ADD CONSTRAINT fk_cars_model FOREIGN KEY (car_model_id) REFERENCES car_models(id);
ALTER TABLE cars ADD CONSTRAINT fk_cars_wheels FOREIGN KEY (wheels_id) REFERENCES spare_parts(id);
ALTER TABLE cars ADD CONSTRAINT fk_cars_transmission FOREIGN KEY (transmission_id) REFERENCES spare_parts(id);
ALTER TABLE cars ADD CONSTRAINT fk_cars_rudder FOREIGN KEY (rudder_id) REFERENCES spare_parts(id);
ALTER TABLE cars ADD CONSTRAINT fk_cars_interior FOREIGN KEY (interior_id) REFERENCES spare_parts(id);

ALTER TABLE orders ADD CONSTRAINT fk_orders_user FOREIGN KEY (client_id) REFERENCES users(id);
ALTER TABLE orders ADD CONSTRAINT fk_orders_manager FOREIGN KEY (car_shop_manager_id) REFERENCES users(id);
ALTER TABLE orders ADD CONSTRAINT fk_orders_car FOREIGN KEY (car_id) REFERENCES cars(id);

ALTER TABLE spare_part_compatibility ADD CONSTRAINT fk_compatibility_spare_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id);
ALTER TABLE spare_part_compatibility ADD CONSTRAINT fk_compatibility_car_model FOREIGN KEY (car_model_id) REFERENCES car_models(id);

ALTER TABLE test_drive_requests ADD CONSTRAINT fk_test_drive_user FOREIGN KEY (client_id) REFERENCES users(id);
ALTER TABLE test_drive_requests ADD CONSTRAINT fk_test_drive_car FOREIGN KEY (car_id) REFERENCES cars(id);

ALTER TABLE spare_part_compatibility ADD PRIMARY KEY (spare_part_id, car_model_id);