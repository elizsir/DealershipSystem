package ru.elizsir.domain.entities.orders.orderStates;

import ru.elizsir.domain.entities.orders.BaseOrder;

public class ApprovedOrderState extends BaseOrderState{

    @Override
    public String getStateName() {
        return "approved";
    }

    @Override
    public void awaitPayment(BaseOrder carOrder) {
        carOrder.transitionTo(new AwaitPaymentOrderState());
    }

    @Override
    public void cancel(BaseOrder carOrder, String cancellationReason) {
        CancelledOrderState state = new CancelledOrderState();
        state.setCancellationReason(cancellationReason);

        carOrder.transitionTo(state);
    }
}