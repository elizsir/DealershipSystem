package ru.elizsir.events;

public enum OutboxEventState {
    CREATED,
    PROCESSING,
    SENT,
    FAILED
}
