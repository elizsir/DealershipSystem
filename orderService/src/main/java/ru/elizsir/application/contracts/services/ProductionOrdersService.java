package ru.elizsir.application.contracts.services;

import org.springframework.security.core.Authentication;
import ru.elizsir.application.dto.request.ProductionOrderRequestDTO;
import ru.elizsir.application.dto.response.ProductionOrderResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ProductionOrdersService {
    ProductionOrderResponseDTO createOrder(UUID clientId, ProductionOrderRequestDTO orderDTO);
    List<ProductionOrderResponseDTO> findAllOrders(Authentication authentication);
    ProductionOrderResponseDTO restoreOrderById(UUID id);
    ProductionOrderResponseDTO findOrderById(UUID id);

    ProductionOrderResponseDTO approveOrder(UUID orderId);
    ProductionOrderResponseDTO awaitPaymentOrder(UUID orderId);
    ProductionOrderResponseDTO cancelOrder(UUID orderId, String cancellationReason);
    ProductionOrderResponseDTO completeOrder(UUID orderId);
    ProductionOrderResponseDTO payOrder(UUID orderId);
    ProductionOrderResponseDTO readyOrder(UUID orderId);

    ProductionOrderResponseDTO acceptOrder(UUID carShopManagerId, UUID orderId);
    boolean isOrderManager(UUID orderId, Authentication authentication);
    boolean isOrderOwner(UUID orderId, Authentication authentication);
    boolean canApprove(UUID orderId, Authentication authentication);
    void deleteOrderById(UUID id);
}
