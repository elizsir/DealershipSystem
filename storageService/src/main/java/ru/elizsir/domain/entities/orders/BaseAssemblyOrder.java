package ru.elizsir.domain.entities.orders;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.MappedSuperclass;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.domain.entities.BaseEntity;
import ru.elizsir.domain.entities.orders.orderStates.BaseAssemblingOrderState;
import ru.elizsir.infrastructure.database.converters.AssemblyOrderStateConverter;

import java.util.UUID;

@SuperBuilder
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
@AllArgsConstructor
@Getter
public abstract class BaseAssemblyOrder extends BaseEntity {
    @Column(name = "source_order_id", nullable = false)
    private final UUID sourceOrderId;

    @Convert(converter = AssemblyOrderStateConverter.class)
    @Column(name = "order_state", nullable = false)
    private BaseAssemblingOrderState state;

    @Column(name = "stock_manager_id")
    private UUID stockManagerId;

    public abstract UUID getCarId();

    public void transitionTo(BaseAssemblingOrderState newState){
        state = newState;
    }
}