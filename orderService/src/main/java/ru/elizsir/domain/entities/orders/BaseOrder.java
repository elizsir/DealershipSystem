package ru.elizsir.domain.entities.orders;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.MappedSuperclass;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.domain.entities.BaseEntity;
import ru.elizsir.domain.entities.orders.orderStates.BaseOrderState;
import ru.elizsir.infrastructure.database.converters.OrderStateConverter;

import java.util.Optional;
import java.util.UUID;

@AllArgsConstructor
@Getter
@SuperBuilder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@MappedSuperclass
public abstract class BaseOrder extends BaseEntity {
    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(name = "car_shop_manager_id")
    private UUID carShopManagerId;

    @Convert(converter = OrderStateConverter.class)
    @Column(name = "order_state", nullable = false)
    private BaseOrderState state;

    public void transitionTo(BaseOrderState newState) {
        state = newState;
    }

    public Optional<String> getCancellationReason(){
        return state.getCancellationReason();
    }
}