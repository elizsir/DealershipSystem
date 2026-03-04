package ru.elizsir.dealershipSystem.domain.entities.cars;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.Fuel;
import ru.elizsir.dealershipSystem.domain.enums.VehicleDrive;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;

import java.awt.*;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class Car {
    private final CarModel carModel;
    private final Fuel fuel;
    private final VehicleDrive vehicleDrive;
    private final UUID id;
    private final CarTarget target;
    private Cost cost;
    private Color color;
    private final SparePart wheels;
    private final SparePart transmission;
    private final SparePart rudder;
    private final SparePart interior;
}