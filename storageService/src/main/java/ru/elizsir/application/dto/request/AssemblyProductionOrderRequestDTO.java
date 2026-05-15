package ru.elizsir.application.dto.request;

import lombok.Getter;
import lombok.Value;

import java.util.UUID;

@Value
@Getter
public class AssemblyProductionOrderRequestDTO {
    UUID sourceOrderId;
    UUID carModelId;
    UUID rudderId;
    UUID wheelsId;
    UUID transmissionId;
    UUID interiorId;
    String color;
}
