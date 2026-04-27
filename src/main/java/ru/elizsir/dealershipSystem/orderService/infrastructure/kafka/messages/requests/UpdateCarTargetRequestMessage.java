package ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.messages.requests;

import lombok.AllArgsConstructor;
import lombok.Value;

import java.util.UUID;

@Value
@AllArgsConstructor
public class UpdateCarTargetRequestMessage extends BaseRequestMessage {
    UUID carId;
    String target;
    String carTarget = "Update car target";
}