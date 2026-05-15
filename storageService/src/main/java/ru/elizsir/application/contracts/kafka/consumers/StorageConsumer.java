package ru.elizsir.application.contracts.kafka.consumers;

public interface StorageConsumer {
    void listen(String json, String header);
}