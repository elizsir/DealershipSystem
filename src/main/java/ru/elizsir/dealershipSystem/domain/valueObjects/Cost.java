package ru.elizsir.dealershipSystem.domain.valueObjects;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Value;

@NoArgsConstructor(force = true)
@AllArgsConstructor
@Value
public class Cost{
    Double cost;
}