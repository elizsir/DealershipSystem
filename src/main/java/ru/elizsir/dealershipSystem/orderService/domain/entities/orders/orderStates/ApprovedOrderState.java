package ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;

public class ApprovedOrderState extends BaseOrderState{

    @Override
    public String getStateName() {
        return "approved";
    }

    @Override
    public void awaitPayment(Order carOrder) {
        carOrder.transitionTo(new AwaitPaymentOrderState());
    }

    @Override
    public void cancel(Order carOrder) {
        carOrder.transitionTo(new CancelledOrderState());
    }
}