package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.storages.UsersStorage;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryUsers implements UsersStorage {
    private Map<UUID, User> users;

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            User newUser = User.builder()
                    .id(UUID.randomUUID())
                    .createdAt(Instant.now())
                    .name(user.getName())
                    .password(user.getPassword())
                    .role(user.getRole())
                    .build();

            users.put(newUser.getId(), newUser);
            return newUser;
        } else{
            User newUser = User.builder()
                    .id(UUID.randomUUID())
                    .createdAt(user.getCreatedAt())
                    .updatedAt(Instant.now())
                    .isDeleted(user.isDeleted())
                    .name(user.getName())
                    .password(user.getPassword())
                    .role(user.getRole())
                    .build();

            users.put(newUser.getId(), newUser);
            return newUser;
        }
    }

    @Override
    public void deleteById(UUID id) {
        for (User user : users.values()){
            if (user.getId() == id && !user.isDeleted()){
                user.setDeleted(true);
                return;
            }
        }
    }

    @Override
    public Optional<User> findById(UUID id) {
        for (User user : users.values()){
            if (user.getId() == id && !user.isDeleted()){
                return Optional.of(user);
            }
        }

        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        return users.values().stream().filter(user -> !user.isDeleted()).toList();
    }
}