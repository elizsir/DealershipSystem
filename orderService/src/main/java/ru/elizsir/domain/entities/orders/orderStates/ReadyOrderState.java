package ru.elizsir.domain.entities.orders.orderStates;


import ru.elizsir.domain.entities.orders.BaseOrder;

public class ReadyOrderState extends BaseOrderState {
    @Override
    public String getStateName() {
        return "ready";
    }

    @Override
    public void complete(BaseOrder carOrder) {
        carOrder.transitionTo(new CompletedOrderState());
    }
}