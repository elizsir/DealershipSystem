package ru.elizsir.domain.entities.orders.orderStates;

public class FailOrderState extends BaseAssemblingOrderState {
    @Override
    public String getStateName() {
        return "fail";
    }
}