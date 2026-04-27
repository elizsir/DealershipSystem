package ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.messages.requests;

import lombok.RequiredArgsConstructor;
import lombok.Value;

import java.util.UUID;

@Value
@RequiredArgsConstructor
public class CheckCarTargetRequestMessage extends BaseRequestMessage {
    UUID carId;
    String expectedTarget;
    String event = "Check car target";
}
