package ru.elizsir.application.contracts.kafka.consumers;

public interface OrderConsumer {
    void listen(String json, String eventType);
}