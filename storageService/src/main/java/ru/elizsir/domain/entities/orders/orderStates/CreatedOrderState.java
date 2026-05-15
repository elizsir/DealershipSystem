package ru.elizsir.domain.entities.orders.orderStates;

import ru.elizsir.domain.entities.orders.BaseAssemblyOrder;

public class CreatedOrderState extends BaseAssemblingOrderState {
    @Override
    public String getStateName() {
        return "created";
    }

    @Override
    public void assemble(BaseAssemblyOrder assemblyOrder){
        assemblyOrder.transitionTo(new AssembledOrderState());
    }

    @Override
    public void fail(BaseAssemblyOrder assemblyOrder){
        assemblyOrder.transitionTo(new FailOrderState());
    }
}