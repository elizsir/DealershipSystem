package ru.elizsir.application.dto.request;

import lombok.Value;

import java.util.UUID;

@Value
public class ProductionOrderRequestDTO {
    UUID carModelId;
    UUID wheelsId;
    UUID transmissionId;
    UUID rudderId;
    UUID interiorId;
    String color;
}
