package ru.elizsir.dealershipSystem.domain.entities.orders;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.orders.orderStates.BaseOrderState;
import ru.elizsir.dealershipSystem.domain.enums.OrderTarget;
import ru.elizsir.dealershipSystem.domain.users.User;

@AllArgsConstructor
@Getter
@SuperBuilder
public class Order extends BaseEntity {
    private User client;
    private User carShopManager;
    private Car car;
    private OrderTarget target;
    private BaseOrderState state;

    public void transitionTo(BaseOrderState newState) {
        state = newState;
    }
}