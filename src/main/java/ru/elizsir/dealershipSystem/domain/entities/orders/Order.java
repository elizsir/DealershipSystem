package ru.elizsir.dealershipSystem.domain.entities.orders;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.orders.orderStates.BaseOrderState;
import ru.elizsir.dealershipSystem.domain.entities.orders.orderStates.OrderStateConverter;
import ru.elizsir.dealershipSystem.domain.enums.OrderTarget;
import ru.elizsir.dealershipSystem.domain.users.User;

@AllArgsConstructor
@Getter
@SuperBuilder
@Entity
@NoArgsConstructor
@Table(name = "orders")
public class Order extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_shop_manager_id", nullable = false)
    private User carShopManager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @Enumerated(EnumType.STRING)
    @Column(name = "target", nullable = false)
    private OrderTarget target;

    @Convert(converter = OrderStateConverter.class)
    @Column(name = "order_state", nullable = false)
    private BaseOrderState state;

    public void transitionTo(BaseOrderState newState) {
        state = newState;
    }
}