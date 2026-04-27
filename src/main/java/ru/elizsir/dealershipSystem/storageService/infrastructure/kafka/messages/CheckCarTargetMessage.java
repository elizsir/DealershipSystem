package ru.elizsir.dealershipSystem.storageService.infrastructure.kafka.messages;

import lombok.RequiredArgsConstructor;
import lombok.Value;

import java.util.UUID;

@Value
@RequiredArgsConstructor
public class CheckCarTargetMessage extends Message{
    UUID carId;
    String expectedTarget;
    String event = "Check car target";
}
