package ru.elizsir.domain.entities.orders.orderStates;

import ru.elizsir.domain.entities.orders.BaseOrder;

public class CreatedOrderState extends BaseOrderState {
    @Override
    public String getStateName() {
        return "created";
    }

    @Override
    public void approve(BaseOrder carOrder) {
        carOrder.transitionTo(new ApprovedOrderState());
    }

    @Override
    public void cancel(BaseOrder carOrder, String cancellationReason) {
        CancelledOrderState state = new CancelledOrderState();
        state.setCancellationReason(cancellationReason);

        carOrder.transitionTo(state);
    }
}