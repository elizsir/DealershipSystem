package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

import java.util.List;
import java.util.UUID;

public interface OrdersStorage {
    void add(Order order);
    void delete(UUID id);
    Order findById(UUID id);
    List<Order> findAll();
}