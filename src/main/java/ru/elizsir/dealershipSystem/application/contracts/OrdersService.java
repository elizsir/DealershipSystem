package ru.elizsir.dealershipSystem.application.contracts;

import ru.elizsir.dealershipSystem.application.dto.OrderDTO;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

import java.util.List;
import java.util.UUID;

public interface OrdersService {
    Order saveOrder(OrderDTO orderDTO);
    List<Order> findAllOrderStock();
    List<Order> findAllOrderProduction();
    List<Order> findAllOrders();
    Order findOrderById(UUID id);
    void deleteOrder(UUID id);
    Order approveOrder(UUID orderId);
    Order awaitPaymentOrder(UUID orderId);
    Order cancelOrder(UUID orderId);
    Order completeOrder(UUID orderId);
    Order payOrder(UUID orderId);
    Order readyOrder(UUID orderId);
}