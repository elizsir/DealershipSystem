package ru.elizsir.domain.entities.cars;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.domain.entities.BaseEntity;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;
import ru.elizsir.domain.enums.CarColor;
import ru.elizsir.domain.enums.CarTarget;
import ru.elizsir.domain.valueObjects.Cost;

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
    @Column(name = "target", nullable = false)
    private CarTarget target;

    @Embedded
    private Cost cost;

    @Enumerated(EnumType.STRING)
    @Column(name = "color", nullable = false)
    private CarColor color;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wheels_id", nullable = false)
    private SparePartInfo wheels;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transmission_id", nullable = false)
    private SparePartInfo transmission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rudder_id", nullable = false)
    private SparePartInfo rudder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interior_id", nullable = false)
    private SparePartInfo interior;
}