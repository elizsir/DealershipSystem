package ru.elizsir.domain.entities.cars;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.domain.entities.BaseEntity;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;
import ru.elizsir.domain.enums.Body;
import ru.elizsir.domain.enums.Fuel;
import ru.elizsir.domain.enums.VehicleDrive;
import ru.elizsir.domain.valueObjects.Cost;
import ru.elizsir.domain.valueObjects.EngineCapacity;
import ru.elizsir.domain.valueObjects.Power;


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

    @Enumerated(EnumType.STRING)
    @Column(name = "fuel", nullable = false)
    private Fuel fuel;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_drive", nullable = false)
    private VehicleDrive vehicleDrive;

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "model", nullable = false)
    private String model;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wheels_id")
    private SparePartInfo wheels;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transmission_id")
    private SparePartInfo transmission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rudder_id")
    private SparePartInfo rudder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interior_id")
    private SparePartInfo interior;

    @Embedded
    private Cost baseCost;
}