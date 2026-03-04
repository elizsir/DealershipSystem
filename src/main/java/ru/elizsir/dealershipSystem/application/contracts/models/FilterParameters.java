package ru.elizsir.dealershipSystem.application.contracts.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.enums.Body;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.Fuel;
import ru.elizsir.dealershipSystem.domain.enums.VehicleDrive;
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
    List<Color> colors;
    List<String> transmissions;
}