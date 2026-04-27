package ru.elizsir.dealershipSystem.storageService.application.dto.request;

import lombok.Value;

import java.util.UUID;

@Value
public class CarModelRequestDTO {
    String body;
    int power;
    int engineCapacity;
    String brand;
    String model;
    UUID wheelsId;
    UUID transmissionId;
    UUID rudderId;
    UUID interiorId;
    Double baseCost;
}