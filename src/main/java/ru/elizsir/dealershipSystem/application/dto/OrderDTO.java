package ru.elizsir.dealershipSystem.application.dto;

import lombok.Value;

import java.util.UUID;

@Value
public class OrderDTO{
    UUID clientId;
    UUID carShopManagerId;
    UUID carId;
    UUID orderId;
    String state;
    String createdAt;
    String updatedAt;
    boolean isDeleted;
}