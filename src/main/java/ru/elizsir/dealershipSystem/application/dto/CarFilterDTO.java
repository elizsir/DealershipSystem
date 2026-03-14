package ru.elizsir.dealershipSystem.application.dto;

import lombok.Value;

import java.util.List;

@Value
public class CarFilterDTO {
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
    String createdAt;
    String updatedAt;
    boolean isDeleted;
}