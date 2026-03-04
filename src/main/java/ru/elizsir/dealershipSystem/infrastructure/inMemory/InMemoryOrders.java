package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.OrdersStorage;

import java.util.List;
import java.util.UUID;

public class InMemoryOrders implements OrdersStorage {
    private List<Order> orders;

    @Override
    public void add(Order order) {
        orders.add(order);
    }

    @Override
    public void delete(UUID id) {
        if (!orders.removeIf(order -> order.getId() == id)){
            throw new SearchException("This order is not found");
        }
    }

    @Override
    public Order findById(UUID id) {
        for (Order order : orders){
            if (order.getId() == id){
                return order;
            }
        }

        throw new SearchException("This order is not found");
    }

    @Override
    public List<Order> findAll() {
        return orders;
    }
}