package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

public interface OrderEventHandler {
    void handle(String json, String eventType);
    OrderEventHandler setNext(OrderEventHandler handler);
}
