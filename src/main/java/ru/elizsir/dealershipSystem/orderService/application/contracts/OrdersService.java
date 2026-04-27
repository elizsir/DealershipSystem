package ru.elizsir.dealershipSystem.orderService.application.contracts;

import org.springframework.security.core.Authentication;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.OrderFilterRequestDTO;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.OrderRequestDTO;
import ru.elizsir.dealershipSystem.orderService.application.dto.response.OrderResponseDTO;

import java.util.List;
import java.util.UUID;

public interface OrdersService {
    OrderResponseDTO createOrder(UUID clientId, OrderRequestDTO orderDTO);
    OrderResponseDTO createOrderWithConfiguration(UUID clientId, OrderRequestDTO orderDTO);
    OrderResponseDTO updateOrder(UUID id, OrderRequestDTO orderDTO);
    void deleteOrderById(UUID id);
    OrderResponseDTO restoreOrderById(UUID id);
    List<OrderResponseDTO> findAllOrders(OrderFilterRequestDTO orderFilterDTO, Authentication authentication);
    OrderResponseDTO findOrderById(UUID id);

    OrderResponseDTO approveOrder(UUID orderId);
    OrderResponseDTO awaitPaymentOrder(UUID orderId);
    OrderResponseDTO cancelOrder(UUID orderId);
    OrderResponseDTO completeOrder(UUID orderId);
    OrderResponseDTO payOrder(UUID orderId);
    OrderResponseDTO readyOrder(UUID orderId);

    OrderResponseDTO acceptOrder(UUID carShopManagerId, UUID orderId);
    boolean isOrderManager(UUID orderId, Authentication authentication);
    boolean isOrderOwner(UUID orderId, Authentication authentication);
    boolean canApprove(UUID orderId, Authentication authentication);
}