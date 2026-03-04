package ru.elizsir.dealershipSystem.domain.entities.orders;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.orders.orderStates.BaseOrderState;
import ru.elizsir.dealershipSystem.domain.enums.OrderTarget;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.UUID;

@AllArgsConstructor
@Getter
@Builder
public class Order {
    private final User client;
    private final User carShopManager;
    private final Car car;
    private final UUID id;
    private final OrderTarget target;
    private BaseOrderState state;

    public void transitionTo(BaseOrderState newState) {
        state = newState;
    }
}