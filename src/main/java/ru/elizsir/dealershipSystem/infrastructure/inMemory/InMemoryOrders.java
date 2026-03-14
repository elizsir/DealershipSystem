package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.domain.entities.orders.orderStates.CreatedOrderState;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.OrdersStorage;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryOrders implements OrdersStorage {
    private Map<UUID, Order> orders;

    @Override
    public Order save(Order order) {
        if (order.getId() == null) {
            Order newOrder = Order.builder()
                    .state(new CreatedOrderState())
                    .car(order.getCar())
                    .carShopManager(order.getCarShopManager())
                    .client(order.getClient())
                    .target(order.getTarget())
                    .id(UUID.randomUUID())
                    .createdAt(Instant.now())
                    .build();
            orders.put(newOrder.getId(), newOrder);
            return newOrder;
        } else{
            Order newOrder = Order.builder()
                    .state(new CreatedOrderState())
                    .car(order.getCar())
                    .carShopManager(order.getCarShopManager())
                    .client(order.getClient())
                    .target(order.getTarget())
                    .id(order.getId())
                    .createdAt(order.getCreatedAt())
                    .updatedAt(Instant.now())
                    .isDeleted(order.isDeleted())
                    .build();
            orders.put(newOrder.getId(), newOrder);
            return newOrder;
        }
    }

    @Override
    public void deleteById(UUID id) {
        for (Order order : orders.values()){
            if (order.getId() == id && !order.isDeleted()){
                order.setDeleted(true);
                return;
            }
        }
    }

    @Override
    public Optional<Order> findById(UUID id) {
        for (Order order : orders.values()){
            if (order.getId() == id && !order.isDeleted()){
                return Optional.of(order);
            }
        }

        return Optional.empty();
    }

    @Override
    public List<Order> findAll() {
        return orders.values().stream().filter(order -> !order.isDeleted()).toList();
    }
}