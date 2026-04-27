package ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.storageService.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.storageService.domain.enums.SparePartCategory;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;

import java.util.Set;

@AllArgsConstructor
@Getter
@SuperBuilder
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "spare_parts")
public class SparePart extends BaseEntity {
    @Embedded
    private Cost cost;

    @Enumerated(EnumType.STRING)
    @Column(name = "spare_part_category", nullable = false)
    private SparePartCategory category;

    @Column(name = "model", nullable = false)
    private String model;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "spare_part_compatibility",
            joinColumns = @JoinColumn(name = "spare_part_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "car_model_id", nullable = false))
    private Set<CarModel> compatibleModels;

    public boolean isCompatible(CarModel model){
        return compatibleModels.contains(model);
    }
}