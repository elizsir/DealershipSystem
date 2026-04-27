package ru.elizsir.dealershipSystem.storageService.application.contracts.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.elizsir.dealershipSystem.storageService.domain.enums.*;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Power;

import java.util.List;

@AllArgsConstructor
@Getter
public class CarFilterParameters {
    private Cost minCost;
    private Cost maxCost;
    private List<String> brands;
    private List<String> models;
    List<Body> bodies;
    List<Fuel> fuels;
    private Power minPower;
    private Power maxPower;
    private EngineCapacity minEngineCapacity;
    private EngineCapacity maxEngineCapacity;
    List<VehicleDrive> vehicleDrives;
    List<CarTarget> targets;
    List<CarColor> colors;
    List<String> transmissions;
}