package ru.elizsir.dealershipSystem.application.contracts;

import ru.elizsir.dealershipSystem.application.dto.OrderDTO;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

import java.util.List;
import java.util.UUID;

public interface OrdersService {
    void addOrderStock(OrderDTO orderDTO);
    void addOrderProduction(OrderDTO orderDTO);
    List<Order> findAllOrderStock();
    List<Order> findAllOrderProduction();
    List<Order> findAllOrders();
    Order findById(UUID id);
    Order findOrderById(UUID id);
    void deleteOrder(UUID id);
    void updateOrderStock(OrderDTO orderDTO);
    void updateOrderProduction(OrderDTO orderDTO);
    void approveOrder(UUID orderId);
    void awaitPaymentOrder(UUID orderId);
    void cancelOrder(UUID orderId);
    void completeOrder(UUID orderId);
    void payOrder(UUID orderId);
    void readyOrder(UUID orderId);
}