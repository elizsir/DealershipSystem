package ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;

public class AwaitPaymentOrderState extends BaseOrderState{
    @Override
    public String getStateName() {
        return "await_payment";
    }

    @Override
    public void pay(Order carOrder) {
        carOrder.transitionTo(new PaidOrderState());
    }

    @Override
    public void cancel(Order carOrder) {
        carOrder.transitionTo(new CancelledOrderState());
    }
}