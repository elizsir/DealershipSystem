package ru.elizsir.dealershipSystem.storageService.domain.entities.cars;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.storageService.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.storageService.domain.enums.CarColor;
import ru.elizsir.dealershipSystem.storageService.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.storageService.domain.enums.Fuel;
import ru.elizsir.dealershipSystem.storageService.domain.enums.VehicleDrive;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;

@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder
@Entity
@Table(name = "cars")
public class Car extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_model_id", nullable = false)
    private CarModel carModel;

    @Enumerated(EnumType.STRING)
    @Column(name = "fuel", nullable = false)
    private Fuel fuel;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_drive", nullable = false)
    private VehicleDrive vehicleDrive;

    @Enumerated(EnumType.STRING)
    @Column(name = "target", nullable = false)
    private CarTarget target;

    @Embedded
    private Cost cost;

    @Enumerated(EnumType.STRING)
    @Column(name = "color", nullable = false)
    private CarColor color;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wheels_id", nullable = false)
    private SparePart wheels;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transmission_id", nullable = false)
    private SparePart transmission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rudder_id", nullable = false)
    private SparePart rudder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interior_id", nullable = false)
    private SparePart interior;
}