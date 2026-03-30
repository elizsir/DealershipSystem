package ru.elizsir.dealershipSystem.application.dto.request;

import lombok.Value;

import java.util.UUID;

@Value
public class OrderRequestDTO {
    UUID clientId;
    UUID carShopManagerId;
    UUID carId;
}