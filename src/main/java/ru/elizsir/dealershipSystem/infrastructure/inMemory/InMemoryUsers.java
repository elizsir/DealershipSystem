package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.UsersStorage;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.List;
import java.util.UUID;

public class InMemoryUsers implements UsersStorage {
    private List<User> users;

    @Override
    public void add(User user) {
        users.add(user);
    }

    @Override
    public void delete(UUID id) {
        if (!users.removeIf(user -> user.getId() == id)){
            throw new SearchException("This user is not found");
        }
    }

    @Override
    public User findById(UUID id) {
        for (User user : users){
            if (user.getId() == id){
                return user;
            }
        }

        throw new SearchException("This user is not found");
    }

    @Override
    public List<User> findAll() {
        return users;
    }
}