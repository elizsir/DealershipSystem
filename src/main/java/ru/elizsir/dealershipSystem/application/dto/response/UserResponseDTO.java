package ru.elizsir.dealershipSystem.application.dto.response;

import lombok.Value;

import java.util.UUID;

@Value
public class UserResponseDTO {
    String name;
    String password;
    String role;
    UUID id;
    String createdAt;
    String updatedAt;
    boolean isDeleted;
}
