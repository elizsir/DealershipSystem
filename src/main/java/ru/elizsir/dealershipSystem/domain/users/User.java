package ru.elizsir.dealershipSystem.domain.users;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.domain.enums.UserRole;

@AllArgsConstructor
@Getter
@SuperBuilder
public class User extends BaseEntity {
    private String name;
    private String password;
    private UserRole role;
}