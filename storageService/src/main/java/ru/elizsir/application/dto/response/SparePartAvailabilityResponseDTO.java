package ru.elizsir.application.dto.response;

import lombok.Value;

import java.util.UUID;

@Value
public class SparePartAvailabilityResponseDTO {
    UUID sparePartInfoId;
    int available;
}