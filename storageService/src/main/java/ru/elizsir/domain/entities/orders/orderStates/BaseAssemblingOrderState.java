package ru.elizsir.domain.entities.orders.orderStates;

import ru.elizsir.domain.entities.orders.BaseAssemblyOrder;
import ru.elizsir.domain.exceptions.DomainValidationException;

public abstract class BaseAssemblingOrderState {
    public abstract String getStateName();

    public void assemble(BaseAssemblyOrder assemblyOrder){
        throw new DomainValidationException("Can not assemble this order");
    }

    public void fail(BaseAssemblyOrder assemblyOrder){
        throw new DomainValidationException("Can not fail this order");
    }
}
