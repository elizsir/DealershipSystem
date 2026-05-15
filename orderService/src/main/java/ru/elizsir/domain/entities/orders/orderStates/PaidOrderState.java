package ru.elizsir.domain.entities.orders.orderStates;


import ru.elizsir.domain.entities.orders.BaseOrder;

public class PaidOrderState extends BaseOrderState{
    @Override
    public String getStateName() {
        return "paid";
    }

    @Override
    public void ready(BaseOrder carOrder) {
        carOrder.transitionTo(new ReadyOrderState());
    }

    @Override
    public void cancel(BaseOrder carOrder, String cancellationReason) {
        CancelledOrderState state = new CancelledOrderState();
        state.setCancellationReason(cancellationReason);

        carOrder.transitionTo(state);
    }
}