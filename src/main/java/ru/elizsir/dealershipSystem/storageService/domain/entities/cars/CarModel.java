package ru.elizsir.dealershipSystem.storageService.domain.entities.cars;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.storageService.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.storageService.domain.enums.Body;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Power;

@AllArgsConstructor
@Getter
@SuperBuilder
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "car_models")
public class CarModel extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(name = "body", nullable = false)
    private Body body;

    @Embedded
    private Power power;

    @Embedded
    private EngineCapacity engineCapacity;

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "model", nullable = false)
    private String model;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wheels_id")
    private SparePart wheels;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transmission_id")
    private SparePart transmission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rudder_id")
    private SparePart rudder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interior_id")
    private SparePart interior;

    @Embedded
    private Cost baseCost;
}