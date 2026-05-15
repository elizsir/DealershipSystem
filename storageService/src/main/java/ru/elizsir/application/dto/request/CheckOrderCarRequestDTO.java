package ru.elizsir.application.dto.request;

import lombok.Value;

import java.util.UUID;

@Value
public class CheckOrderCarRequestDTO {
    UUID carId;
    UUID orderId;
}
