package ru.elizsir.dealershipSystem.domain.users;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.enums.UserRole;

import java.util.UUID;

@AllArgsConstructor
@Getter
public class User {
    private final UUID id;
    private String name;
    private String password;
    private final UserRole role;
}