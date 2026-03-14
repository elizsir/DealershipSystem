package ru.elizsir.dealershipSystem.domain.entities.spareParts;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.enums.SparePartCategory;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;

import java.util.Set;

@AllArgsConstructor
@Getter
@SuperBuilder
public class SparePart extends BaseEntity {
    private Cost cost;
    private SparePartCategory category;
    private String model;
    private Set<CarModel> compatibleModels;

    public boolean isCompatible(CarModel model){
        return compatibleModels.contains(model);
    }
}