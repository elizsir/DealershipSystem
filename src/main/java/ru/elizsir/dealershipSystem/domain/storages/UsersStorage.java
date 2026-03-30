package ru.elizsir.dealershipSystem.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.UUID;

@Repository
public interface UsersStorage extends JpaRepository<User, UUID> { }