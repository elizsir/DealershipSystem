package ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates;

public class CancelledOrderState extends BaseOrderState {
    @Override
    public String getStateName() {
        return "cancelled";
    }
}