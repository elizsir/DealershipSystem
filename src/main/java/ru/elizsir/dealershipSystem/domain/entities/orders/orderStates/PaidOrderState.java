package ru.elizsir.dealershipSystem.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

public class PaidOrderState extends BaseOrderState{

    @Override
    public void ready(Order carOrder) {
        carOrder.transitionTo(new ReadyOrderState());
    }
}