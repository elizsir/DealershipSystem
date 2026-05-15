package ru.elizsir.application.contracts.services;

import org.springframework.security.core.Authentication;
import ru.elizsir.application.dto.request.StockOrderRequestDTO;
import ru.elizsir.application.dto.response.StockOrderResponseDTO;


import java.util.List;
import java.util.UUID;

public interface StockOrdersService {
    StockOrderResponseDTO createOrder(UUID clientId, StockOrderRequestDTO orderDTO);
    List<StockOrderResponseDTO> findAllOrders(Authentication authentication);
    StockOrderResponseDTO restoreOrderById(UUID id);
    StockOrderResponseDTO findOrderById(UUID id);

    StockOrderResponseDTO approveOrder(UUID orderId);
    StockOrderResponseDTO awaitPaymentOrder(UUID orderId);
    StockOrderResponseDTO cancelOrder(UUID orderId, String cancellationReason);
    StockOrderResponseDTO completeOrder(UUID orderId);
    StockOrderResponseDTO payOrder(UUID orderId);
    StockOrderResponseDTO readyOrder(UUID orderId);

    StockOrderResponseDTO acceptOrder(UUID carShopManagerId, UUID orderId);
    boolean isOrderManager(UUID orderId, Authentication authentication);
    boolean isOrderOwner(UUID orderId, Authentication authentication);
    boolean canApprove(UUID orderId, Authentication authentication);
    void deleteOrderById(UUID id);
}