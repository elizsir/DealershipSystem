--changeset elizsir:21
CREATE TABLE IF NOT EXISTS outbox_events (
                                             id UUID PRIMARY KEY NOT NULL,
                                             state VARCHAR(50) NOT NULL DEFAULT FALSE,
                                             created_at TIMESTAMP NOT NULL,
                                             body VARCHAR(1000) NOT NULL,
                                             trace_id UUID NOT NULL,
    event_type VARCHAR(50) NOT NULL
    );