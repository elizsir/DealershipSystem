package ru.elizsir.dealershipSystem.storageService.domain.entities.orders.orderStates;

public class FailOrderState extends BaseOrderState{
    @Override
    public String getStateName() {
        return "fail";
    }
}