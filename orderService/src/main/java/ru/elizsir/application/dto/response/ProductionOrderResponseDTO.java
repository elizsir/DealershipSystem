package ru.elizsir.application.dto.response;

import lombok.Value;

import java.util.UUID;

@Value
public class ProductionOrderResponseDTO{
    UUID clientId;
    UUID carShopManagerId;
    UUID carModelId;
    UUID wheelsId;
    UUID transmissionId;
    UUID interiorId;
    UUID rudderId;
    String color;
    UUID orderId;
    String state;
    String createdAt;
    String updatedAt;
    String cancellationReason;
    boolean isDeleted;
}