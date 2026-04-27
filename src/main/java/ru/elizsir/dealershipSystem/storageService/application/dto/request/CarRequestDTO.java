package ru.elizsir.dealershipSystem.storageService.application.dto.request;

import lombok.Value;

import java.util.UUID;

@Value
public class CarRequestDTO {
    UUID carModelId;
    String fuel;
    String vehicleDrive;
    String target;
    Double cost;
    String color;
    UUID wheelsId;
    UUID transmissionId;
    UUID rudderId;
    UUID interiorId;
}