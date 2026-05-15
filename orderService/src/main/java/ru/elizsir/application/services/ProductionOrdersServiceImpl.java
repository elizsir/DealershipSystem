package ru.elizsir.application.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.elizsir.application.contracts.services.ProductionOrdersService;
import ru.elizsir.application.dto.request.ProductionOrderRequestDTO;
import ru.elizsir.application.dto.response.ProductionOrderResponseDTO;
import ru.elizsir.application.exceptions.ConversionException;
import ru.elizsir.application.mapping.ProductionOrderMapper;
import ru.elizsir.converters.UUIDConverter;
import ru.elizsir.domain.entities.orders.ProductionOrder;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.domain.storages.OutboxEventsStorage;
import ru.elizsir.domain.storages.ProductionOrdersStorage;
import ru.elizsir.events.OutboxEvent;
import ru.elizsir.events.OutboxEventState;
import ru.elizsir.messages.request.ProductionOrderOperationMessage;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class ProductionOrdersServiceImpl implements ProductionOrdersService {
    private final ProductionOrdersStorage productionOrdersStorage;
    private final ProductionOrderMapper productionOrderMapper;
    private final OutboxEventsStorage outboxEventsStorage;
    private final ObjectMapper objectMapper;

    @Override
    public boolean canApprove(UUID orderId, Authentication authentication){
        ProductionOrderResponseDTO order = findOrderById(orderId);

        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"))
                && order.getCarShopManagerId() != null
                && order.getCarShopManagerId().equals(UUID.fromString(authentication.getName()));
    }

    @Override
    public boolean isOrderOwner(UUID orderId, Authentication authentication){
        UUID userId = UUID.fromString(authentication.getName());
        ProductionOrderResponseDTO order = findOrderById(orderId);
        return order.getClientId().equals(userId);
    }

    @Override
    public boolean isOrderManager(UUID orderId, Authentication authentication){
        UUID managerId = UUID.fromString(authentication.getName());
        ProductionOrderResponseDTO order = findOrderById(orderId);
        return order.getCarShopManagerId().equals(managerId);
    }

    @Override
    @Transactional
    public ProductionOrderResponseDTO acceptOrder(UUID carShopManagerId, UUID orderId){

        if (productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        ProductionOrder order = productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();

        return productionOrderMapper.toDTO(productionOrdersStorage.save(ProductionOrder.builder()
                .state(order.getState())
                .carModelId(order.getCarModelId())
                .wheelsId(order.getWheelsId())
                .transmissionId(order.getTransmissionId())
                .interiorId(order.getInteriorId())
                .rudderId(order.getRudderId())
                .color(order.getColor())
                .carShopManagerId(carShopManagerId)
                .clientId(order.getClientId())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .id(orderId)
                .isDeleted(order.isDeleted())
                .build()));
    }

    @Transactional
    @Override
    public ProductionOrderResponseDTO createOrder(UUID clientId, ProductionOrderRequestDTO orderDTO) {

        ProductionOrder order = productionOrderMapper.toModel(orderDTO, clientId, null, null);

        ProductionOrder result = productionOrdersStorage.save(order);

        String traceIdStr = MDC.get("traceId");
        UUID traceId = UUIDConverter.fromString(traceIdStr);

        ProductionOrderOperationMessage message = ProductionOrderOperationMessage.builder()
                .carModelId(order.getCarModelId())
                .wheelsId(order.getWheelsId())
                .transmissionId(order.getTransmissionId())
                .rudderId(order.getRudderId())
                .interiorId(order.getInteriorId())
                .color(order.getColor().name())
                .orderId(result.getId())
                .traceId(traceId)
                .build();

        try {
            log.info("Saving to outbox: orderId={}, traceId={}", result.getId(), traceId);

            outboxEventsStorage.save(OutboxEvent.builder()
                    .json(objectMapper.writeValueAsString(message))
                    .eventType("check spare parts")
                    .traceId(traceId)
                    .outboxEventState(OutboxEventState.CREATED)
                    .build());

            log.info("Saved to outbox: orderId={}, traceId={}", result.getId(), traceId);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize: orderId={}, traceId={}", result.getId(), traceId, e);
            throw new ConversionException();
        }

        return productionOrderMapper.toDTO(productionOrdersStorage.findByIdAndIsDeletedFalse(result.getId()).get());
    }

    @Override
    public List<ProductionOrderResponseDTO> findAllOrders(Authentication authentication){
        List<ProductionOrder> orders = productionOrdersStorage.findAll();
        return orders.stream().map(productionOrderMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public ProductionOrderResponseDTO findOrderById(UUID id){
        if (productionOrdersStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        return productionOrderMapper.toDTO(productionOrdersStorage.findByIdAndIsDeletedFalse(id).get());
    }

    @Transactional
    @Override
    public void deleteOrderById(UUID id){
        if (productionOrdersStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        ProductionOrder order = productionOrdersStorage.findById(id).get();
        order.setDeleted(true);

        productionOrdersStorage.save(order);
    }

    @Transactional
    @Override
    public ProductionOrderResponseDTO restoreOrderById(UUID id){
        if (productionOrdersStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        ProductionOrder order = productionOrdersStorage.findById(id).get();
        order.setDeleted(false);

        return productionOrderMapper.toDTO(productionOrdersStorage.save(order));
    }

    @Override
    public ProductionOrderResponseDTO approveOrder(UUID orderId) {
        if (productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        ProductionOrder order = productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();

        order.getState().approve(order);
        productionOrdersStorage.save(order);

        return findOrderById(orderId);
    }

    @Transactional
    @Override
    public ProductionOrderResponseDTO awaitPaymentOrder(UUID orderId) {
        if (productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        ProductionOrder order = productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();
        order.getState().awaitPayment(order);

        return productionOrderMapper.toDTO(productionOrdersStorage.save(order));
    }

    @Override
    @Transactional
    public ProductionOrderResponseDTO cancelOrder(UUID orderId, String cancellationReason) {
        if (productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        ProductionOrder order = productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();
        order.getState().cancel(order, cancellationReason);

        return productionOrderMapper.toDTO(productionOrdersStorage.save(order));
    }

    @Override
    @Transactional
    public ProductionOrderResponseDTO completeOrder(UUID orderId) {
        if (productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        ProductionOrder order = productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();
        order.getState().complete(order);

        return productionOrderMapper.toDTO(productionOrdersStorage.save(order));
    }

    @Override
    @Transactional
    public ProductionOrderResponseDTO payOrder(UUID orderId) {
        if (productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        ProductionOrder order = productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();
        order.getState().pay(order);

        String traceIdStr = MDC.get("traceId");
        UUID traceId = UUIDConverter.fromString(traceIdStr);

        ProductionOrderOperationMessage message = ProductionOrderOperationMessage.builder()
                .carModelId(order.getCarModelId())
                .wheelsId(order.getWheelsId())
                .transmissionId(order.getTransmissionId())
                .rudderId(order.getRudderId())
                .interiorId(order.getInteriorId())
                .color(order.getColor().name())
                .orderId(orderId)
                .traceId(traceId)
                .build();

        try {
            log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

            outboxEventsStorage.save(OutboxEvent.builder()
                    .eventType("assembling production car")
                    .json(objectMapper.writeValueAsString(message))
                    .traceId(traceId)
                    .outboxEventState(OutboxEventState.CREATED)
                    .build());

            log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

        } catch (JsonProcessingException e) {
            log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

            throw new ConversionException();
        }

        return productionOrderMapper.toDTO(productionOrdersStorage.save(order));
    }

    @Override
    @Transactional
    public ProductionOrderResponseDTO readyOrder(UUID orderId) {
        if (productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        ProductionOrder order = productionOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();
        order.getState().ready(order);

        return productionOrderMapper.toDTO(productionOrdersStorage.save(order));
    }
}