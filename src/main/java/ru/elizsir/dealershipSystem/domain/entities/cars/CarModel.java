package ru.elizsir.dealershipSystem.domain.entities.cars;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.enums.Body;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.domain.valueObjects.Power;

@AllArgsConstructor
@Getter
@SuperBuilder
public class CarModel extends BaseEntity {
    private Body body;
    private Power power;
    private EngineCapacity engineCapacity;
    private String brand;
    private String model;
    private SparePart wheels;
    private SparePart transmission;
    private SparePart rudder;
    private SparePart interior;
    private Cost baseCost;
}