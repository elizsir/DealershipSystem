package ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;

public class PaidOrderState extends BaseOrderState{
    @Override
    public String getStateName() {
        return "paid";
    }

    @Override
    public void ready(Order carOrder) {
        carOrder.transitionTo(new ReadyOrderState());
    }
}