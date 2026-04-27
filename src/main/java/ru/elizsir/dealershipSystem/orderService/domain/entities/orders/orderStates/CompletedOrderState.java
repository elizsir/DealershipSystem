package ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates;

public class CompletedOrderState extends BaseOrderState {
    @Override
    public String getStateName() {
        return "completed";
    }
}