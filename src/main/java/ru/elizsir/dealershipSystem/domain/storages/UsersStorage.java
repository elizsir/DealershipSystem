package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.List;
import java.util.UUID;

public interface UsersStorage {
    void add(User user);
    void delete(UUID id);
    User findById(UUID id);
    List<User> findAll();
}