package ru.elizsir.dealershipSystem.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

public class PaidOrderState extends BaseOrderState{
    private final String stateName = "paid";

    @Override
    public void ready(Order carOrder) {
        carOrder.transitionTo(new ReadyOrderState());
    }
}