package ru.elizsir.dealershipSystem.storageService.infrastructure.kafka.messages;

import lombok.AllArgsConstructor;
import lombok.Value;

import java.util.UUID;

@Value
@AllArgsConstructor
public class UpdateCarTargetMessage extends Message{
    UUID carId;
    String target;
    String carTarget = "Update car target";
}