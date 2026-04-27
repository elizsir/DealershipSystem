package ru.elizsir.dealershipSystem.orderService.application.dto.request;

import lombok.Value;

import java.time.LocalDateTime;
import java.util.UUID;

@Value
public class TestDriveRequestDTO {
    UUID carId;
    LocalDateTime startTime;
}