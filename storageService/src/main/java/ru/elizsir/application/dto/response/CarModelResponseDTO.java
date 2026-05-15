package ru.elizsir.application.dto.response;

import lombok.Value;

import java.util.UUID;

@Value
public class CarModelResponseDTO{
    String body;
    String fuel;
    String vehicleDrive;
    int power;
    int engineCapacity;
    String brand;
    String model;
    UUID wheelsId;
    UUID transmissionId;
    UUID rudderId;
    UUID interiorId;
    UUID carModelId;
    Double baseCost;
    String createdAt;
    String updatedAt;
    boolean isDeleted;
}