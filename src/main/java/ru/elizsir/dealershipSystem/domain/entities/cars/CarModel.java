package ru.elizsir.dealershipSystem.domain.entities.cars;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.enums.Body;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.domain.valueObjects.Power;

import java.util.UUID;

@AllArgsConstructor
@Getter
@Builder
public class CarModel{
    private final Body body;
    private final Power power;
    private final EngineCapacity engineCapacity;
    private final String brand;
    private final String model;
    private final SparePart wheels;
    private final SparePart transmission;
    private final SparePart rudder;
    private final SparePart interior;
    private final UUID id;
    private Cost baseCost;
}