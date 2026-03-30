package ru.elizsir.dealershipSystem.application.contracts;

import ru.elizsir.dealershipSystem.application.dto.request.OrderFilterRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.OrderRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.OrderResponseDTO;

import java.util.List;
import java.util.UUID;

public interface OrdersService {
    OrderResponseDTO saveOrder(UUID id, OrderRequestDTO orderDTO);
    void deleteOrderById(UUID id);
    OrderResponseDTO restoreOrderById(UUID id);
    List<OrderResponseDTO> findAllOrders(OrderFilterRequestDTO orderFilterDTO);
    OrderResponseDTO findOrderById(UUID id);

    OrderResponseDTO approveOrder(UUID orderId);
    OrderResponseDTO awaitPaymentOrder(UUID orderId);
    OrderResponseDTO cancelOrder(UUID orderId);
    OrderResponseDTO completeOrder(UUID orderId);
    OrderResponseDTO payOrder(UUID orderId);
    OrderResponseDTO readyOrder(UUID orderId);
}