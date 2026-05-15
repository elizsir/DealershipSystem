package ru.elizsir.infrastructure.database.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.elizsir.domain.entities.orders.orderStates.AssembledOrderState;
import ru.elizsir.domain.entities.orders.orderStates.BaseAssemblingOrderState;
import ru.elizsir.domain.entities.orders.orderStates.CreatedOrderState;
import ru.elizsir.domain.entities.orders.orderStates.FailOrderState;
import ru.elizsir.domain.exceptions.DomainValidationException;

@Converter
public class AssemblyOrderStateConverter implements AttributeConverter<BaseAssemblingOrderState, String> {
    public String convertToDatabaseColumn(BaseAssemblingOrderState state){
        return state.getStateName();
    }

    public BaseAssemblingOrderState convertToEntityAttribute(String state){
        switch (state.toLowerCase()){
            case "assembled" : return new AssembledOrderState();
            case "fail" : return new FailOrderState();
            case "created" : return new CreatedOrderState();
            default : throw new DomainValidationException("Incorrect order state");
        }
    }
}