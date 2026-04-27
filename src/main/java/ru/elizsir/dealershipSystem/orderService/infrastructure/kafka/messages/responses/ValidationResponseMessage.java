package ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.messages.responses;

import lombok.AllArgsConstructor;
import lombok.Value;

@AllArgsConstructor
@Value
public class ValidationResponseMessage extends BaseResponseMessage{
    String event;
    boolean response;
}