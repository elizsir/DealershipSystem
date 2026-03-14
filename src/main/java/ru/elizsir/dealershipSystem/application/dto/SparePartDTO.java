package ru.elizsir.dealershipSystem.application.dto;

import lombok.Value;

import java.util.Set;
import java.util.UUID;

@Value
public class SparePartDTO {
    Double cost;
    String category;
    String model;
    UUID sparePartId;
    Set<UUID> compatibleModels;
    String createdAt;
    String updatedAt;
    boolean isDeleted;
}