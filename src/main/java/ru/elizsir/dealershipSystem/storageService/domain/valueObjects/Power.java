package ru.elizsir.dealershipSystem.storageService.domain.valueObjects;

import lombok.NoArgsConstructor;
import lombok.Value;
import ru.elizsir.dealershipSystem.storageService.domain.exceptions.DomainValidationException;

@Value
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED, force = true)
public class Power{
    Integer power;

    public Power(int power) {
        if (power < 0){
            throw new DomainValidationException("Power cannot be negative");
        }
        this.power = power;
    }
}