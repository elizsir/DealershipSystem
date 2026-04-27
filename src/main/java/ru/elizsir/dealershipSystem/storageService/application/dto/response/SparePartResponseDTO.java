package ru.elizsir.dealershipSystem.storageService.application.dto.response;

import lombok.Value;

import java.util.Set;
import java.util.UUID;

@Value
public class SparePartResponseDTO {
    Double cost;
    String category;
    String model;
    UUID sparePartId;
    Set<UUID> compatibleModels;
    String createdAt;
    String updatedAt;
    boolean isDeleted;
}