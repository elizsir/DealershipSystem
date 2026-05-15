package ru.elizsir.application.dto.request;

import lombok.Value;

import java.util.UUID;

@Value
public class CarRequestDTO {
    UUID carModelId;
    String target;
    String color;
    UUID wheelsId;
    UUID transmissionId;
    UUID rudderId;
    UUID interiorId;
}