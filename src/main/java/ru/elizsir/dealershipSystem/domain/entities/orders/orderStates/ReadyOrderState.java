package ru.elizsir.dealershipSystem.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

public class ReadyOrderState extends BaseOrderState {

    @Override
    public void complete(Order carOrder) {
        carOrder.transitionTo(new CompletedOrderState());
    }
}