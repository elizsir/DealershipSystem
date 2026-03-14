package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsersStorage {
    User save(User user);
    void deleteById(UUID id);
    Optional<User> findById(UUID id);
    List<User> findAll();
}