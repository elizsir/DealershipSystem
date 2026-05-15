package ru.elizsir.domain.entities.orders.orderStates;


import ru.elizsir.domain.entities.orders.BaseOrder;

public class AwaitPaymentOrderState extends BaseOrderState {
    @Override
    public String getStateName() {
        return "await_payment";
    }

    @Override
    public void pay(BaseOrder carOrder) {
        carOrder.transitionTo(new PaidOrderState());
    }

    @Override
    public void cancel(BaseOrder carOrder, String cancellationReason) {
        CancelledOrderState state = new CancelledOrderState();
        state.setCancellationReason(cancellationReason);

        carOrder.transitionTo(state);
    }
}