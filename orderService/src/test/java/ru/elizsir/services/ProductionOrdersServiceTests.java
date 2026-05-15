package ru.elizsir.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.elizsir.application.dto.request.ProductionOrderRequestDTO;
import ru.elizsir.application.dto.response.ProductionOrderResponseDTO;
import ru.elizsir.application.mapping.ProductionOrderMapper;
import ru.elizsir.application.services.ProductionOrdersServiceImpl;
import ru.elizsir.domain.entities.orders.ProductionOrder;
import ru.elizsir.domain.entities.orders.orderStates.BaseOrderState;
import ru.elizsir.domain.enums.CarColor;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.domain.storages.OutboxEventsStorage;
import ru.elizsir.domain.storages.ProductionOrdersStorage;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductionOrdersServiceTests {

    private final UUID clientId = UUID.randomUUID();
    private final UUID managerId = UUID.randomUUID();
    private final UUID orderId = UUID.randomUUID();
    private final UUID carModelId = UUID.randomUUID();
    private final UUID wheelsId = UUID.randomUUID();
    private final UUID transmissionId = UUID.randomUUID();
    private final UUID rudderId = UUID.randomUUID();
    private final UUID interiorId = UUID.randomUUID();

    @Mock
    private ProductionOrdersStorage productionOrdersStorage;
    @Mock
    private ProductionOrderMapper productionOrderMapper;
    @Mock
    private OutboxEventsStorage outboxEventsStorage;
    @Mock
    private BaseOrderState orderState;
    @Mock
    private ProductionOrder productionOrder;
    @Mock
    private ProductionOrderResponseDTO productionOrderResponseDTO;

    private ObjectMapper objectMapper;

    @InjectMocks
    private ProductionOrdersServiceImpl productionOrdersService;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        try {
            var field = ProductionOrdersServiceImpl.class.getDeclaredField("objectMapper");
            field.setAccessible(true);
            field.set(productionOrdersService, objectMapper);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject objectMapper", e);
        }
    }

    @Test
    public void createProductionOrderSuccess() throws Exception {
        // Arrange
        ProductionOrderRequestDTO orderDTO = new ProductionOrderRequestDTO(carModelId, wheelsId, transmissionId, rudderId, interiorId, "pink");

        when(productionOrderMapper.toModel(eq(orderDTO), eq(clientId), eq(null), eq(null)))
                .thenReturn(productionOrder);
        when(productionOrdersStorage.save(productionOrder)).thenReturn(productionOrder);
        when(productionOrder.getId()).thenReturn(orderId);
        when(productionOrder.getColor()).thenReturn(CarColor.PINK);
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(productionOrder));
        when(productionOrderMapper.toDTO(productionOrder)).thenReturn(productionOrderResponseDTO);

        // Act
        ProductionOrderResponseDTO result = productionOrdersService.createOrder(clientId, orderDTO);

        // Assert
        assertNotNull(result);
        verify(productionOrdersStorage, times(1)).save(productionOrder);
        verify(outboxEventsStorage, times(1)).save(any());
    }

    @Test
    public void acceptProductionOrderSuccess() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(productionOrder));
        when(productionOrdersStorage.save(any(ProductionOrder.class))).thenReturn(productionOrder);
        when(productionOrderMapper.toDTO(productionOrder)).thenReturn(productionOrderResponseDTO);

        // Act
        ProductionOrderResponseDTO result = productionOrdersService.acceptOrder(managerId, orderId);

        // Assert
        assertNotNull(result);
        verify(productionOrdersStorage, times(1)).save(any(ProductionOrder.class));
    }

    @Test
    public void acceptProductionOrderNotFoundFailure() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> productionOrdersService.acceptOrder(managerId, orderId));
        assertEquals("Order not found", exception.getMessage());
    }

    @Test
    public void findProductionOrderByIdSuccess() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(productionOrder));
        when(productionOrderMapper.toDTO(productionOrder)).thenReturn(productionOrderResponseDTO);

        // Act
        ProductionOrderResponseDTO result = productionOrdersService.findOrderById(orderId);

        // Assert
        assertNotNull(result);
        verify(productionOrdersStorage, atLeast(1)).findByIdAndIsDeletedFalse(orderId);
    }

    @Test
    public void findProductionOrderByIdNotFoundFailure() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> productionOrdersService.findOrderById(orderId));
        assertEquals("Order not found", exception.getMessage());
    }

    @Test
    public void deleteProductionOrderByIdSuccess() {
        // Arrange
        when(productionOrdersStorage.findById(orderId)).thenReturn(Optional.of(productionOrder));
        doNothing().when(productionOrder).setDeleted(true);
        when(productionOrdersStorage.save(productionOrder)).thenReturn(productionOrder);

        // Act and Assert
        assertDoesNotThrow(() -> productionOrdersService.deleteOrderById(orderId));
        verify(productionOrder, times(1)).setDeleted(true);
        verify(productionOrdersStorage, times(1)).save(productionOrder);
    }

    @Test
    public void restoreProductionOrderByIdSuccess() {
        // Arrange
        when(productionOrdersStorage.findById(orderId)).thenReturn(Optional.of(productionOrder));
        doNothing().when(productionOrder).setDeleted(false);
        when(productionOrdersStorage.save(productionOrder)).thenReturn(productionOrder);
        when(productionOrderMapper.toDTO(productionOrder)).thenReturn(productionOrderResponseDTO);

        // Act
        ProductionOrderResponseDTO result = productionOrdersService.restoreOrderById(orderId);

        // Assert
        assertNotNull(result);
        verify(productionOrder, times(1)).setDeleted(false);
        verify(productionOrdersStorage, times(1)).save(productionOrder);
    }

    @Test
    public void approveProductionOrderSuccess() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(productionOrder));
        when(productionOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).approve(productionOrder);
        when(productionOrdersStorage.save(productionOrder)).thenReturn(productionOrder);
        when(productionOrderMapper.toDTO(productionOrder)).thenReturn(productionOrderResponseDTO);

        // Act
        ProductionOrderResponseDTO result = productionOrdersService.approveOrder(orderId);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).approve(productionOrder);
        verify(productionOrdersStorage, times(1)).save(productionOrder);
    }

    @Test
    public void approveProductionOrderNotFoundFailure() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> productionOrdersService.approveOrder(orderId));
        assertEquals("Order not found", exception.getMessage());
    }

    @Test
    public void cancelProductionOrderSuccess() {
        // Arrange
        String cancellationReason = "Out of stock";
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(productionOrder));
        when(productionOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).cancel(productionOrder, cancellationReason);
        when(productionOrdersStorage.save(productionOrder)).thenReturn(productionOrder);
        when(productionOrderMapper.toDTO(productionOrder)).thenReturn(productionOrderResponseDTO);

        // Act
        ProductionOrderResponseDTO result = productionOrdersService.cancelOrder(orderId, cancellationReason);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).cancel(productionOrder, cancellationReason);
        verify(productionOrdersStorage, times(1)).save(productionOrder);
    }

    @Test
    public void cancelProductionOrderNotFoundFailure() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> productionOrdersService.cancelOrder(orderId, "Some reason"));
        assertEquals("Order not found", exception.getMessage());
    }

    @Test
    public void payProductionOrderSuccess() throws Exception {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(productionOrder));
        when(productionOrder.getState()).thenReturn(orderState);
        when(productionOrder.getColor()).thenReturn(CarColor.PINK);
        doNothing().when(orderState).pay(productionOrder);
        when(productionOrdersStorage.save(productionOrder)).thenReturn(productionOrder);
        when(productionOrderMapper.toDTO(productionOrder)).thenReturn(productionOrderResponseDTO);

        // Act
        ProductionOrderResponseDTO result = productionOrdersService.payOrder(orderId);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).pay(productionOrder);
        verify(productionOrdersStorage, times(1)).save(productionOrder);
        verify(outboxEventsStorage, times(1)).save(any());
    }

    @Test
    public void payProductionOrderNotFoundFailure() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> productionOrdersService.payOrder(orderId));
        assertEquals("Order not found", exception.getMessage());
    }

    @Test
    public void completeProductionOrderSuccess() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(productionOrder));
        when(productionOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).complete(productionOrder);
        when(productionOrdersStorage.save(productionOrder)).thenReturn(productionOrder);
        when(productionOrderMapper.toDTO(productionOrder)).thenReturn(productionOrderResponseDTO);

        // Act
        ProductionOrderResponseDTO result = productionOrdersService.completeOrder(orderId);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).complete(productionOrder);
        verify(productionOrdersStorage, times(1)).save(productionOrder);
    }

    @Test
    public void readyProductionOrderSuccess() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(productionOrder));
        when(productionOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).ready(productionOrder);
        when(productionOrdersStorage.save(productionOrder)).thenReturn(productionOrder);
        when(productionOrderMapper.toDTO(productionOrder)).thenReturn(productionOrderResponseDTO);

        // Act
        ProductionOrderResponseDTO result = productionOrdersService.readyOrder(orderId);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).ready(productionOrder);
        verify(productionOrdersStorage, times(1)).save(productionOrder);
    }

    @Test
    public void awaitPaymentProductionOrderSuccess() {
        // Arrange
        when(productionOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(productionOrder));
        when(productionOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).awaitPayment(productionOrder);
        when(productionOrdersStorage.save(productionOrder)).thenReturn(productionOrder);
        when(productionOrderMapper.toDTO(productionOrder)).thenReturn(productionOrderResponseDTO);

        // Act
        ProductionOrderResponseDTO result = productionOrdersService.awaitPaymentOrder(orderId);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).awaitPayment(productionOrder);
        verify(productionOrdersStorage, times(1)).save(productionOrder);
    }
}