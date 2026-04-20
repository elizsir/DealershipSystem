package ru.elizsir.dealershipSystem.application.dto.response;

import lombok.Value;

import java.util.UUID;

@Value
public class OrderResponseDTO{
    UUID clientId;
    UUID carShopManagerId;
    UUID carId;
    UUID orderId;
    String state;
    String createdAt;
    String updatedAt;
    String target;
    boolean isDeleted;
}