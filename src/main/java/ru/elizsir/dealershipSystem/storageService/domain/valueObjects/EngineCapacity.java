package ru.elizsir.dealershipSystem.storageService.domain.valueObjects;

import lombok.NoArgsConstructor;
import lombok.Value;
import ru.elizsir.dealershipSystem.storageService.domain.exceptions.DomainValidationException;

@Value
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED, force = true)
public class EngineCapacity{
    Integer engineCapacity;

    public EngineCapacity(int engineCapacity) {
        if (engineCapacity < 0){
            throw new DomainValidationException("EngineCapacity cannot be negative");
        }
        this.engineCapacity = engineCapacity;
    }
}