package ru.elizsir.dealershipSystem.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

public class AwaitPaymentOrderState extends BaseOrderState{

    @Override
    public void pay(Order carOrder) {
        carOrder.transitionTo(new PaidOrderState());
    }

    @Override
    public void cancel(Order carOrder) {
        carOrder.transitionTo(new CancelledOrderState());
    }
}