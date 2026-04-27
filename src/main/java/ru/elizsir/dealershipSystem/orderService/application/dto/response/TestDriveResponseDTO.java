package ru.elizsir.dealershipSystem.orderService.application.dto.response;

import lombok.Value;

import java.time.LocalDateTime;
import java.util.UUID;

@Value
public class TestDriveResponseDTO {
    UUID clientId;
    UUID carId;
    LocalDateTime startTime;
    UUID requestId;
    String createdAt;
    String updatedAt;
    boolean isDeleted;
}