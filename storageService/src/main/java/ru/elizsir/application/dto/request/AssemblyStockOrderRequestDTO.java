package ru.elizsir.application.dto.request;

import lombok.Value;

import java.util.UUID;

@Value
public class AssemblyStockOrderRequestDTO {
    UUID sourceOrderId;
    UUID carId;
}
