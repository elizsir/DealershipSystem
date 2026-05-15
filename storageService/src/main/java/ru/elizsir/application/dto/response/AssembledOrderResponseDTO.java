package ru.elizsir.application.dto.response;

import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
public class AssembledOrderResponseDTO {
    UUID id;
    UUID sourceOrderId;
    UUID carId;
    UUID stockManagerId;
    Instant createdAt;
    Instant updatedAt;
    boolean isDeleted;
}
