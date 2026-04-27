package ru.elizsir.dealershipSystem.storageService.application.dto.request;

import lombok.Value;

import java.util.Set;
import java.util.UUID;

@Value
public class SparePartRequestDTO {
    Double cost;
    String category;
    String model;
    Set<UUID> compatibleModels;
}