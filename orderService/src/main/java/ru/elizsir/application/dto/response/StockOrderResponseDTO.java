package ru.elizsir.application.dto.response;

import lombok.Value;

import java.util.UUID;

@Value
public class StockOrderResponseDTO{
    UUID clientId;
    UUID carShopManagerId;
    UUID carId;
    UUID orderId;
    String state;
    String createdAt;
    String updatedAt;
    String cancellationReason;
    boolean isDeleted;
}