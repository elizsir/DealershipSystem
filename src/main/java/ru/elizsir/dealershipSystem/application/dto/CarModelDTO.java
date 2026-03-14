package ru.elizsir.dealershipSystem.application.dto;

import lombok.Value;

import java.util.UUID;

@Value
public class CarModelDTO{
    String body;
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