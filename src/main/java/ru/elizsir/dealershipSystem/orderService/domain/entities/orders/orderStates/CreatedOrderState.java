package ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;

public class CreatedOrderState extends BaseOrderState{
    @Override
    public String getStateName() {
        return "created";
    }

    @Override
    public void approve(Order carOrder) {
        carOrder.transitionTo(new ApprovedOrderState());
    }

    @Override
    public void cancel(Order carOrder) {
        carOrder.transitionTo(new CancelledOrderState());
    }
}