package ru.elizsir.dealershipSystem.storageService.domain.entities.orders.orderStates;

public class AssembledOrderState extends BaseOrderState{
    @Override
    public String getStateName() {
        return "assembled";
    }
}
