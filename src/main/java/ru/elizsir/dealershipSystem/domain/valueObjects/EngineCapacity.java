package ru.elizsir.dealershipSystem.domain.valueObjects;

import lombok.Value;
import ru.elizsir.dealershipSystem.domain.exceptions.DomainValidationException;

@Value
public class EngineCapacity{
    Integer engineCapacity;

    public EngineCapacity(int engineCapacity) {
        if (engineCapacity < 0){
            throw new DomainValidationException("EngineCapacity cannot be negative");
        }
        this.engineCapacity = engineCapacity;
    }
}