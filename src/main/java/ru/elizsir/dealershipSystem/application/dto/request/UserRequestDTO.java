package ru.elizsir.dealershipSystem.application.dto.request;

import lombok.Value;

@Value
public class UserRequestDTO{
    String name;
    String password;
    String role;
}
