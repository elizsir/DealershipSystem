package ru.elizsir.application.contracts.services;

import org.springframework.security.core.Authentication;
import ru.elizsir.application.dto.request.AssemblyProductionOrderRequestDTO;
import ru.elizsir.application.dto.request.AssemblyStockOrderRequestDTO;
import ru.elizsir.application.dto.response.AssembledOrderResponseDTO;

import java.util.UUID;

public interface AssemblyOrdersService {
    void createAssemblyProductionOrder(AssemblyProductionOrderRequestDTO assemblyProductionOrderRequestDTO);
    void createAssemblyStockOrder(AssemblyStockOrderRequestDTO assemblyStockOrderRequestDTO);
    AssembledOrderResponseDTO assemblingStockOrder(UUID assemblyStockOrderId);
    AssembledOrderResponseDTO assemblingProductionOrder(UUID assemblyProductionOrderId);
    AssembledOrderResponseDTO acceptProductionOrder(UUID warehouseAdminId, UUID assemblyProductionOrderId);
    AssembledOrderResponseDTO acceptStockOrder(UUID warehouseAdminId, UUID assemblyStockOrderId);

    boolean isOrderManager(UUID orderId, Authentication authentication);

    void deleteStockAssemblyOrderById(UUID id);
    void deleteProductionAssemblyOrderById(UUID id);
    AssembledOrderResponseDTO restoreStockAssemblyOrderById(UUID id);
    AssembledOrderResponseDTO restoreProductionAssemblyOrderById(UUID id);
}
