package ru.elizsir.dealershipSystem.storageService.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.storageService.domain.entities.orders.AssemblyOrder;
import ru.elizsir.dealershipSystem.storageService.domain.exceptions.DomainValidationException;

public class CreatedOrderState extends BaseOrderState{
    @Override
    public String getStateName() {
        return "created";
    }

    @Override
    public void assemble(AssemblyOrder assemblyOrder){
        assemblyOrder.transitionTo(new AssembledOrderState());
    }

    @Override
    public void fail(AssemblyOrder assemblyOrder){
        assemblyOrder.transitionTo(new FailOrderState());
    }
}