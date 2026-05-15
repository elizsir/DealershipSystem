--changeset elizsir:25
DELETE FROM spare_part_availability;

INSERT INTO spare_part_availability (spare_part_id, available)
SELECT
    spi.id,
    0 as available
FROM spare_parts_info spi
LEFT JOIN spare_part_availability spa ON spi.id = spa.spare_part_id