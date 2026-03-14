package ru.elizsir.dealershipSystem.application.dto;

import lombok.Value;

import java.time.LocalDateTime;
import java.util.UUID;

@Value
public class TestDriveRequestDTO {
    UUID clientId;
    UUID carId;
    LocalDateTime startTime;
    UUID requestId;
    String createdAt;
    String updatedAt;
    boolean isDeleted;
}