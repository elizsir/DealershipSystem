package ru.elizsir.dealershipSystem.domain.entities.orders.orderStates;

import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

@Getter
public abstract class BaseOrderState{
    protected String stateName;

    public void approve(Order carOrder){
        throw new IllegalStateException("Order is not in the Created status");
    }

    public void awaitPayment(Order carOrder){
        throw new IllegalStateException("Order is not in the Approved status");
    }

    public void pay(Order carOrder){
        throw new IllegalStateException("Order is not in the Await payment status");
    }

    public void ready(Order carOrder){
        throw new IllegalStateException("Order is not in the Paid status");
    }

    public void complete(Order carOrder){
        throw new IllegalStateException("Order is not in the Ready status");
    }

    public void cancel(Order carOrder){
        throw new IllegalStateException("Order cannot be canceled. It has been paid");
    }
}