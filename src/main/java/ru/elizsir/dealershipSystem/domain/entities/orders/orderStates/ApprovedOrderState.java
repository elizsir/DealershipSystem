package ru.elizsir.dealershipSystem.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

public class ApprovedOrderState extends BaseOrderState{

    @Override
    public void awaitPayment(Order carOrder) {
        carOrder.transitionTo(new AwaitPaymentOrderState());
    }

    @Override
    public void cancel(Order carOrder) {
        carOrder.transitionTo(new CancelledOrderState());
    }
}