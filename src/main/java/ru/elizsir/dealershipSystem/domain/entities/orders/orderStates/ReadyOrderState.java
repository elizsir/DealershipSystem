package ru.elizsir.dealershipSystem.domain.entities.orders.orderStates;

import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

public class ReadyOrderState extends BaseOrderState {
    private final String stateName = "ready";

    @Override
    public void complete(Order carOrder) {
        carOrder.transitionTo(new CompletedOrderState());
    }
}