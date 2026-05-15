--changeset elizsir:8
ALTER TABLE processed_events
RENAME COLUMN event_id TO trace_id;