package ru.elizsir.dealershipSystem.domain.valueObjects;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Value;
import ru.elizsir.dealershipSystem.domain.exceptions.DomainValidationException;

@Value
@NoArgsConstructor(force = true)
@AllArgsConstructor
public class EngineCapacity{
    Integer engineCapacity;

    public EngineCapacity(int engineCapacity) {
        if (engineCapacity < 0){
            throw new DomainValidationException("EngineCapacity cannot be negative");
        }
        this.engineCapacity = engineCapacity;
    }
}