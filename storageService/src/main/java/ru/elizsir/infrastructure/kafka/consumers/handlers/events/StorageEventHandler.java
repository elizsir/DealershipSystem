package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

public interface StorageEventHandler {
    void handle(String json, String eventType);
    StorageEventHandler setNext(StorageEventHandler handler);
}
