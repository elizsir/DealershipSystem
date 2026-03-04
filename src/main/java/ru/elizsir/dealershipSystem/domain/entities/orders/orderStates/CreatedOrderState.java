package ru.elizsir.dealershipSystem.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

public class CreatedOrderState extends BaseOrderState{

    @Override
    public void approve(Order carOrder) {
        carOrder.transitionTo(new ApprovedOrderState());
    }

    @Override
    public void cancel(Order carOrder) {
        carOrder.transitionTo(new CancelledOrderState());
    }
}