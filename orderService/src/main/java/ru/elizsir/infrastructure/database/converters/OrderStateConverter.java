package ru.elizsir.infrastructure.database.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.elizsir.domain.entities.orders.orderStates.*;
import ru.elizsir.domain.exceptions.DomainValidationException;

@Converter
public class OrderStateConverter implements AttributeConverter<BaseOrderState, String> {
    public String convertToDatabaseColumn(BaseOrderState state){
        return state.getStateName();
    }

    public BaseOrderState convertToEntityAttribute(String state){
        switch (state.toLowerCase()){
            case "approved" : return new ApprovedOrderState();
            case "await_payment" : return new AwaitPaymentOrderState();
            case "cancelled" : return new CancelledOrderState();
            case "completed" : return new CompletedOrderState();
            case "created" : return new CreatedOrderState();
            case "paid" : return new PaidOrderState();
            case "ready" : return new ReadyOrderState();
            default : throw new DomainValidationException("Incorrect order state");
        }
    }
}