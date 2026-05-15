package ru.elizsir.application.dto.response;

import lombok.Value;

import java.util.UUID;

@Value
public class CarResponseDTO {
    UUID carModelId;
    UUID carId;
    String target;
    Double cost;
    String color;
    UUID wheelsId;
    UUID transmissionId;
    UUID rudderId;
    UUID interiorId;
    String createdAt;
    String updatedAt;
    boolean isDeleted;
}