package ru.elizsir.dealershipSystem.application.dto.request;

import lombok.Value;

import java.time.LocalDateTime;
import java.util.UUID;

@Value
public class TestDriveRequestDTO {
    UUID clientId;
    UUID carId;
    LocalDateTime startTime;
}