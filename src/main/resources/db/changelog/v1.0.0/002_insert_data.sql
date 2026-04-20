--liquibase formatted sql
--changeset elizsir:9 splitStatements:false endDelimiter:""

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM users WHERE name = 'SYSTEM_ADMIN') THEN
        DECLARE
            WHEELS_m_sport_19_id UUID := gen_random_uuid();
            WHEELS_standard_17_id UUID := gen_random_uuid();
            WHEELS_aero_18_id UUID := gen_random_uuid();

            TRANSMISSION_mechanic_6mt_id UUID := gen_random_uuid();
            TRANSMISSION_automatic_8at_id UUID := gen_random_uuid();
            TRANSMISSION_automatic_10at_id UUID := gen_random_uuid();

            RUDDER_m_sport_with_heated_id UUID := gen_random_uuid();
            RUDDER_sport_leather_standard_id UUID := gen_random_uuid();

            INTERIOR_dakota_leather_id UUID := gen_random_uuid();
            INTERIOR_sport_performance_id UUID := gen_random_uuid();
            INTERIOR_fabric_graphite_id UUID := gen_random_uuid();

            bmw_320i_id UUID := gen_random_uuid();
            bmw_330i_id UUID := gen_random_uuid();
            bmw_340i_id UUID := gen_random_uuid();
BEGIN
INSERT INTO users(id, name, password, role, created_at, updated_at, is_deleted)
VALUES
    (gen_random_uuid(), 'SYSTEM_ADMIN', 'SYSTEM_ADMIN', 'SYSTEM_ADMIN', NOW(), NOW(), false);

INSERT INTO car_models(id, body, power, engine_capacity, brand, model, wheels_id, transmission_id,
                       rudder_id, interior_id, cost, created_at, updated_at, is_deleted)
VALUES
    (bmw_320i_id, 'SEDAN', 150, 30, 'bmw', '320i', WHEELS_standard_17_id,
     TRANSMISSION_automatic_8at_id, RUDDER_sport_leather_standard_id, INTERIOR_fabric_graphite_id,
     7000000, NOW(), NOW(), false),

    (bmw_330i_id, 'CONVERTIBLE', 160, 40, 'bmw', '330i', WHEELS_aero_18_id,
     TRANSMISSION_automatic_8at_id, RUDDER_sport_leather_standard_id, INTERIOR_sport_performance_id,
     8000000, NOW(), NOW(), false),

    (bmw_340i_id, 'CONVERTIBLE', 200, 50, 'bmw', '340i', WHEELS_m_sport_19_id,
     TRANSMISSION_automatic_10at_id, RUDDER_m_sport_with_heated_id, INTERIOR_sport_performance_id,
     8000000, NOW(), NOW(), false);

INSERT INTO spare_parts(id, cost, spare_part_category, model, created_at, updated_at, is_deleted)
VALUES
    (WHEELS_m_sport_19_id, 95000, 'WHEELS', 'm_sport_19', NOW(), NOW(), false),
    (WHEELS_aero_18_id, 45000, 'WHEELS', 'aero_18', NOW(), NOW(), false),
    (TRANSMISSION_mechanic_6mt_id, -30000, 'TRANSMISSION', 'mechanic_6mt', NOW(), NOW(), false),
    (RUDDER_m_sport_with_heated_id, 25000, 'RUDDER', 'm_sport_with_heated', NOW(), NOW(), false),
    (INTERIOR_dakota_leather_id, 110000, 'INTERIOR', 'dakota_leather', NOW(), NOW(), false),
    (INTERIOR_sport_performance_id, 160000, 'INTERIOR', 'sport_performance', NOW(), NOW(), false),
    (WHEELS_standard_17_id, 100000, 'WHEELS', 'standard_17', NOW(), NOW(), false),
    (TRANSMISSION_automatic_8at_id, 50000, 'TRANSMISSION', 'automatic_8at', NOW(), NOW(), false),
    (TRANSMISSION_automatic_10at_id, 200000, 'TRANSMISSION', 'automatic_10at', NOW(), NOW(), false),
    (RUDDER_sport_leather_standard_id, 250000, 'RUDDER', 'sport_leather_standard', NOW(), NOW(), false),
    (INTERIOR_fabric_graphite_id, 60000, 'INTERIOR', 'fabric_graphite', NOW(), NOW(), false);

INSERT INTO spare_part_compatibility(spare_part_id, car_model_id)
VALUES
    (WHEELS_m_sport_19_id, bmw_320i_id),
    (WHEELS_m_sport_19_id, bmw_330i_id),
    (WHEELS_m_sport_19_id, bmw_340i_id),
    (WHEELS_standard_17_id, bmw_320i_id),
    (WHEELS_aero_18_id, bmw_320i_id),
    (WHEELS_aero_18_id, bmw_330i_id),

    (TRANSMISSION_mechanic_6mt_id, bmw_320i_id),
    (TRANSMISSION_mechanic_6mt_id, bmw_330i_id),
    (TRANSMISSION_automatic_8at_id, bmw_320i_id),
    (TRANSMISSION_automatic_8at_id, bmw_330i_id),
    (TRANSMISSION_automatic_10at_id, bmw_340i_id),

    (RUDDER_m_sport_with_heated_id, bmw_320i_id),
    (RUDDER_m_sport_with_heated_id, bmw_330i_id),
    (RUDDER_m_sport_with_heated_id, bmw_340i_id),
    (RUDDER_sport_leather_standard_id, bmw_320i_id),
    (RUDDER_sport_leather_standard_id, bmw_330i_id),

    (INTERIOR_dakota_leather_id, bmw_320i_id),
    (INTERIOR_dakota_leather_id, bmw_330i_id),
    (INTERIOR_sport_performance_id, bmw_330i_id),
    (INTERIOR_sport_performance_id, bmw_340i_id),

    (INTERIOR_fabric_graphite_id, bmw_320i_id);
END;
END IF;
END $$;