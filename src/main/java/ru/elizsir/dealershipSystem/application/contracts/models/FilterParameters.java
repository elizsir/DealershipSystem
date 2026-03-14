package ru.elizsir.dealershipSystem.application.contracts.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.enums.*;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.domain.valueObjects.Power;

import java.awt.*;
import java.util.List;

@AllArgsConstructor
@Getter
public class FilterParameters {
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