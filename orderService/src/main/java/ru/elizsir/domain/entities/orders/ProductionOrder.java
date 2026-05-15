package ru.elizsir.domain.entities.orders;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.domain.enums.CarColor;

import java.util.UUID;

@AllArgsConstructor
@Getter
@SuperBuilder
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "production_orders")
public class ProductionOrder extends BaseOrder {

    @Column(name = "car_model_id", nullable = false)
    private UUID carModelId;

    @Column(name = "wheels_id", nullable = false)
    private UUID wheelsId;

    @Column(name = "rudder_id", nullable = false)
    private UUID rudderId;

    @Column(name = "transmission_id", nullable = false)
    private UUID transmissionId;

    @Column(name = "interior_id", nullable = false)
    private UUID interiorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "color", nullable = false)
    private CarColor color;
}
