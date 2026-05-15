package ru.elizsir.domain.entities.orders;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.domain.enums.CarColor;

import java.util.UUID;

@Entity
@SuperBuilder
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
@AllArgsConstructor
@Table(name = "assembly_production_orders")
@Getter
public class AssemblyProductionOrder extends BaseAssemblyOrder {
    @Column(name = "car_id")
    private UUID carId;

    @Column(name = "car_model_id", nullable = false)
    private final UUID carModelId;

    @Column(name = "wheels_id")
    private final UUID wheelsID;

    @Column(name = "interior_id")
    private final UUID interiorId;

    @Column(name = "rudder_id")
    private final UUID rudderId;

    @Column(name = "transmission_id")
    private final UUID transmissionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "color", nullable = false)
    private final CarColor color;
}
