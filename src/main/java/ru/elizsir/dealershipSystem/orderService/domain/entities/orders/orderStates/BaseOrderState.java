package ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates;

import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.orderService.domain.exceptions.DomainValidationException;

public abstract class BaseOrderState{
    public abstract String getStateName();

    public void approve(Order carOrder){
        throw new DomainValidationException("Order is not in the Created status");
    }

    public void awaitPayment(Order carOrder){
        throw new DomainValidationException("Order is not in the Approved status");
    }

    public void pay(Order carOrder){
        throw new DomainValidationException("Order is not in the Await payment status");
    }

    public void ready(Order carOrder){
        throw new DomainValidationException("Order is not in the Paid status");
    }

    public void complete(Order carOrder){
        throw new DomainValidationException("Order is not in the Ready status");
    }

    public void cancel(Order carOrder){
        throw new DomainValidationException("Order cannot be canceled. It has been paid");
    }
}