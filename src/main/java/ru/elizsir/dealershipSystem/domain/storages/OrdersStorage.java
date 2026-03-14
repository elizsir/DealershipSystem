package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrdersStorage {
    Order save(Order order);
    void deleteById(UUID id);
    Optional<Order> findById(UUID id);
    List<Order> findAll();
}