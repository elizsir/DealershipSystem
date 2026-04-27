package ru.elizsir.dealershipSystem.storageService.application.dto.request;

import lombok.Value;

import java.util.List;

@Value
public class CarFilterRequestDTO {
    Double minCost;
    Double maxCost;
    List<String> brands;
    List<String> models;
    List<String> bodies;
    List<String> fuels;
    Integer minPower;
    Integer maxPower;
    Integer minEngineCapacity;
    Integer maxEngineCapacity;
    List<String> vehicleDrives;
    List<String> transmissions;
    List<String> targets;
    List<String> colors;
}