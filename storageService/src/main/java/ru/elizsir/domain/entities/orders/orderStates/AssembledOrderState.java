package ru.elizsir.domain.entities.orders.orderStates;

public class AssembledOrderState extends BaseAssemblingOrderState {
    @Override
    public String getStateName() {
        return "assembled";
    }
}
