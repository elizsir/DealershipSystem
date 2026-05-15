--changeset elizsir:11
CREATE TABLE IF NOT EXISTS spare_part_availability(
                                                       spare_part_id UUID NOT NULL PRIMARY KEY,
                                                       available INTEGER NOT NULL
);