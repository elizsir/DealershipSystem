--changeset elizsir:23
ALTER TABLE processed_events
RENAME COLUMN event_id TO trace_id;