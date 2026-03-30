package ru.elizsir.dealershipSystem.domain.valueObjects;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Value;
import ru.elizsir.dealershipSystem.domain.exceptions.DomainValidationException;

@Value
@NoArgsConstructor(force = true)
@AllArgsConstructor
public class Power{
    Integer power;

    public Power(int power) {
        if (power < 0){
            throw new DomainValidationException("Power cannot be negative");
        }
        this.power = power;
    }
}