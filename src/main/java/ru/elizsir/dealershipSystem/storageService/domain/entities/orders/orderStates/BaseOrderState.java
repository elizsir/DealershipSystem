package ru.elizsir.dealershipSystem.storageService.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.storageService.domain.entities.orders.AssemblyOrder;
import ru.elizsir.dealershipSystem.storageService.domain.exceptions.DomainValidationException;

public abstract class BaseOrderState {
    public abstract String getStateName();

    public void assemble(AssemblyOrder assemblyOrder){
        throw new DomainValidationException("Can not assemble this order");
    }

    public void fail(AssemblyOrder assemblyOrder){
        throw new DomainValidationException("Can not fail this order");
    }
}
