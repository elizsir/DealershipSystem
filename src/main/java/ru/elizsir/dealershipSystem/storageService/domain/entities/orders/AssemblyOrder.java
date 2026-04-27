package ru.elizsir.dealershipSystem.storageService.domain.entities.orders;

import ru.elizsir.dealershipSystem.storageService.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.storageService.domain.entities.orders.orderStates.BaseOrderState;

import java.util.UUID;

public class AssemblyOrder extends BaseEntity {
    private UUID sourceOrderId;
    private BaseOrderState state;

    public void transitionTo(BaseOrderState newState){
        state = newState;
    }
}