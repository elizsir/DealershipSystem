package ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.elizsir.dealershipSystem.orderService.domain.exceptions.DomainValidationException;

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