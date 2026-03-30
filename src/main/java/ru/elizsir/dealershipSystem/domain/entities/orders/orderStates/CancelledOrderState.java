package ru.elizsir.dealershipSystem.domain.entities.orders.orderStates;

public class CancelledOrderState extends BaseOrderState {
    @Override
    public String getStateName() {
        return "cancelled";
    }
}