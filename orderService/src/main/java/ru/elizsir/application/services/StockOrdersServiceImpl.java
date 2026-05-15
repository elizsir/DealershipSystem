package ru.elizsir.application.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.elizsir.application.contracts.services.StockOrdersService;
import ru.elizsir.application.dto.request.StockOrderRequestDTO;
import ru.elizsir.application.dto.response.StockOrderResponseDTO;
import ru.elizsir.application.exceptions.ConversionException;
import ru.elizsir.application.mapping.StockOrderMapper;
import ru.elizsir.converters.UUIDConverter;
import ru.elizsir.domain.entities.orders.StockOrder;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.domain.storages.OutboxEventsStorage;
import ru.elizsir.domain.storages.StockOrdersStorage;
import ru.elizsir.events.OutboxEvent;
import ru.elizsir.messages.request.StockOrderOperationMessage;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class StockOrdersServiceImpl implements StockOrdersService {
    private final StockOrdersStorage stockOrdersStorage;
    private final StockOrderMapper stockOrderMapper;
    private final ObjectMapper objectMapper;
    private final OutboxEventsStorage outboxEventsStorage;

    @Override
    public boolean canApprove(UUID orderId, Authentication authentication){
        StockOrderResponseDTO order = findOrderById(orderId);

        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"))
                && order.getCarShopManagerId() != null
                && order.getCarShopManagerId().equals(UUID.fromString(authentication.getName()));
    }

    @Override
    public boolean isOrderOwner(UUID orderId, Authentication authentication){
        UUID userId = UUID.fromString(authentication.getName());
        StockOrderResponseDTO order = findOrderById(orderId);
        return order.getClientId().equals(userId);
    }

    @Override
    public boolean isOrderManager(UUID orderId, Authentication authentication){
        UUID managerId = UUID.fromString(authentication.getName());
        StockOrderResponseDTO order = findOrderById(orderId);
        return order.getCarShopManagerId().equals(managerId);
    }

    @Override
    @Transactional
    public StockOrderResponseDTO acceptOrder(UUID carShopManagerId, UUID orderId){

        if (stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        StockOrder order = stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();

        return stockOrderMapper.toDTO(stockOrdersStorage.save(StockOrder.builder()
                .state(order.getState())
                .carId(order.getCarId())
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
    public StockOrderResponseDTO createOrder(UUID clientId, StockOrderRequestDTO orderDTO) {

        StockOrder order = stockOrderMapper.toModel(orderDTO, clientId, null, null);

        StockOrder result = stockOrdersStorage.save(order);

        String traceIdStr = MDC.get("traceId");
        UUID traceId = UUIDConverter.fromString(traceIdStr);

        StockOrderOperationMessage message = StockOrderOperationMessage.builder()
                .carId(order.getCarId())
                .traceId(traceId)
                .orderId(order.getId())
                .build();

        try {
            log.info("Saving to outbox: orderId={}, traceId={}", result.getId(), traceId);

            outboxEventsStorage.save(OutboxEvent.builder()
                    .json(objectMapper.writeValueAsString(message))
                    .eventType("check order car")
                    .traceId(traceId)
                    .build());

            log.info("Saved to outbox: orderId={}, traceId={}", result.getId(), traceId);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize: orderId={}, traceId={}", result.getId(), traceId, e);

            throw new ConversionException();
        }

        return stockOrderMapper.toDTO(stockOrdersStorage.findByIdAndIsDeletedFalse(result.getId()).get());
    }

    @Override
    public List<StockOrderResponseDTO> findAllOrders(Authentication authentication){
        List<StockOrder> orders = stockOrdersStorage.findAll();
        return orders.stream().map(stockOrderMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public StockOrderResponseDTO findOrderById(UUID id){
        if (stockOrdersStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        return stockOrderMapper.toDTO(stockOrdersStorage.findByIdAndIsDeletedFalse(id).get());
    }

    @Transactional
    @Override
    public void deleteOrderById(UUID id){
        if (stockOrdersStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        StockOrder order = stockOrdersStorage.findById(id).get();
        order.setDeleted(true);

        stockOrdersStorage.save(order);
    }

    @Transactional
    @Override
    public StockOrderResponseDTO restoreOrderById(UUID id){
        if (stockOrdersStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        StockOrder order = stockOrdersStorage.findById(id).get();
        order.setDeleted(false);

        return stockOrderMapper.toDTO(stockOrdersStorage.save(order));
    }

    @Override
    public StockOrderResponseDTO approveOrder(UUID orderId) {
        if (stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        StockOrder order = stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();

        order.getState().approve(order);
        stockOrdersStorage.save(order);

        return findOrderById(orderId);
    }

    @Transactional
    @Override
    public StockOrderResponseDTO awaitPaymentOrder(UUID orderId) {
        if (stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        StockOrder order = stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();
        order.getState().awaitPayment(order);

        return stockOrderMapper.toDTO(stockOrdersStorage.save(order));
    }

    @Override
    @Transactional
    public StockOrderResponseDTO cancelOrder(UUID orderId, String cancellationReason) {
        if (stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        StockOrder order = stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();
        order.getState().cancel(order, cancellationReason);

        return stockOrderMapper.toDTO(stockOrdersStorage.save(order));
    }

    @Override
    @Transactional
    public StockOrderResponseDTO completeOrder(UUID orderId) {
        if (stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        StockOrder order = stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();
        order.getState().complete(order);

        return stockOrderMapper.toDTO(stockOrdersStorage.save(order));
    }

    @Override
    @Transactional
    public StockOrderResponseDTO payOrder(UUID orderId) {
        if (stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        StockOrder order = stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();
        order.getState().pay(order);

        String traceIdStr = MDC.get("traceId");
        UUID traceId = UUIDConverter.fromString(traceIdStr);

        StockOrderOperationMessage message = StockOrderOperationMessage.builder()
                .carId(order.getCarId())
                .traceId(traceId)
                .orderId(orderId)
                .build();

        try {
            log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

            outboxEventsStorage.save(OutboxEvent.builder()
                    .json(objectMapper.writeValueAsString(message))
                    .eventType("assembling stock car")
                    .traceId(traceId)
                    .build());

            log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

            throw new ConversionException();
        }

        return stockOrderMapper.toDTO(stockOrdersStorage.save(order));
    }

    @Override
    @Transactional
    public StockOrderResponseDTO readyOrder(UUID orderId) {
        if (stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        StockOrder order = stockOrdersStorage.findByIdAndIsDeletedFalse(orderId).get();
        order.getState().ready(order);

        return stockOrderMapper.toDTO(stockOrdersStorage.save(order));
    }
}