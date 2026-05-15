package ru.elizsir.domain.entities.orders.orderStates;


import ru.elizsir.domain.entities.orders.BaseOrder;
import ru.elizsir.domain.exceptions.DomainValidationException;

import java.util.Optional;

public abstract class BaseOrderState{
    public abstract String getStateName();

    public void approve(BaseOrder carOrder){
        throw new DomainValidationException("Order is not in the Created status");
    }

    public void awaitPayment(BaseOrder carOrder){
        throw new DomainValidationException("Order is not in the Approved status");
    }

    public void pay(BaseOrder carOrder){
        throw new DomainValidationException("Order is not in the Await payment status");
    }

    public void ready(BaseOrder carOrder){
        throw new DomainValidationException("Order is not in the Paid status");
    }

    public void complete(BaseOrder carOrder){
        throw new DomainValidationException("Order is not in the Ready status");
    }

    public void cancel(BaseOrder carOrder, String cancellationReason){
        throw new DomainValidationException("Order cannot be canceled. It has been paid");
    }

    public Optional<String> getCancellationReason(){
        return Optional.empty();
    }
}