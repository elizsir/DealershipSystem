package ru.elizsir.dealershipSystem.domain.entities.spareParts;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.enums.SparePartCategory;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;

import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
@Getter
@Builder
public class SparePart {
    private Cost cost;
    private final SparePartCategory category;
    private final String model;
    private final UUID id;
    private final Set<CarModel> compatibleModels;

    public boolean isCompatible(CarModel model){
        return compatibleModels.contains(model);
    }
}