package ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;

public class ReadyOrderState extends BaseOrderState {
    @Override
    public String getStateName() {
        return "ready";
    }

    @Override
    public void complete(Order carOrder) {
        carOrder.transitionTo(new CompletedOrderState());
    }
}