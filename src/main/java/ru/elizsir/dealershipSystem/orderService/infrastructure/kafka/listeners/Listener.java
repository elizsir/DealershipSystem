package ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.listeners;

public interface Listener {
    void listen(String json);
}