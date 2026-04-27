package ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.senders;

import com.fasterxml.jackson.core.JsonProcessingException;
import ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.messages.requests.BaseRequestMessage;

public interface Sender {
    void send(BaseRequestMessage message) throws JsonProcessingException;
}