package ru.elizsir.dealershipSystem.domain.entities.cars;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.enums.CarColor;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.Fuel;
import ru.elizsir.dealershipSystem.domain.enums.VehicleDrive;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;

@Getter
@AllArgsConstructor
@SuperBuilder
public class Car extends BaseEntity {
    private CarModel carModel;
    private Fuel fuel;
    private VehicleDrive vehicleDrive;
    private CarTarget target;
    private Cost cost;
    private CarColor color;
    private SparePart wheels;
    private SparePart transmission;
    private SparePart rudder;
    private SparePart interior;
}