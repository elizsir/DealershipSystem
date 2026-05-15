package ru.elizsir.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.elizsir.application.dto.request.StockOrderRequestDTO;
import ru.elizsir.application.dto.response.StockOrderResponseDTO;
import ru.elizsir.application.mapping.StockOrderMapper;
import ru.elizsir.application.services.StockOrdersServiceImpl;
import ru.elizsir.domain.entities.orders.StockOrder;
import ru.elizsir.domain.entities.orders.orderStates.BaseOrderState;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.domain.storages.OutboxEventsStorage;
import ru.elizsir.domain.storages.StockOrdersStorage;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StockOrdersServiceTests {

    private final UUID clientId = UUID.randomUUID();
    private final UUID managerId = UUID.randomUUID();
    private final UUID orderId = UUID.randomUUID();
    private final UUID carId = UUID.randomUUID();

    @Mock
    private StockOrdersStorage stockOrdersStorage;
    @Mock
    private StockOrderMapper stockOrderMapper;
    @Mock
    private OutboxEventsStorage outboxEventsStorage;
    @Mock
    private BaseOrderState orderState;
    @Mock
    private StockOrder stockOrder;
    @Mock
    private StockOrderResponseDTO stockOrderResponseDTO;

    private ObjectMapper objectMapper;

    @InjectMocks
    private StockOrdersServiceImpl stockOrdersService;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        try {
            var field = StockOrdersServiceImpl.class.getDeclaredField("objectMapper");
            field.setAccessible(true);
            field.set(stockOrdersService, objectMapper);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject objectMapper", e);
        }
    }

    @Test
    public void createStockOrderSuccess() throws Exception {
        // Arrange
        StockOrderRequestDTO orderDTO = new StockOrderRequestDTO(carId);

        when(stockOrderMapper.toModel(eq(orderDTO), eq(clientId), eq(null), eq(null)))
                .thenReturn(stockOrder);
        when(stockOrdersStorage.save(stockOrder)).thenReturn(stockOrder);
        when(stockOrder.getId()).thenReturn(orderId);
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(stockOrder));
        when(stockOrderMapper.toDTO(stockOrder)).thenReturn(stockOrderResponseDTO);

        // Act
        StockOrderResponseDTO result = stockOrdersService.createOrder(clientId, orderDTO);

        // Assert
        assertNotNull(result);
        verify(stockOrdersStorage, times(1)).save(stockOrder);
        verify(outboxEventsStorage, times(1)).save(any());
    }

    @Test
    public void acceptStockOrderSuccess() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(stockOrder));
        when(stockOrdersStorage.save(any(StockOrder.class))).thenReturn(stockOrder);
        when(stockOrderMapper.toDTO(stockOrder)).thenReturn(stockOrderResponseDTO);

        // Act
        StockOrderResponseDTO result = stockOrdersService.acceptOrder(managerId, orderId);

        // Assert
        assertNotNull(result);
        verify(stockOrdersStorage, times(1)).save(any(StockOrder.class));
    }

    @Test
    public void acceptStockOrderNotFoundFailure() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> stockOrdersService.acceptOrder(managerId, orderId));
        assertEquals("Order not found", exception.getMessage());
    }

    @Test
    public void findStockOrderByIdSuccess() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(stockOrder));
        when(stockOrderMapper.toDTO(stockOrder)).thenReturn(stockOrderResponseDTO);

        // Act
        StockOrderResponseDTO result = stockOrdersService.findOrderById(orderId);

        // Assert
        assertNotNull(result);
        verify(stockOrdersStorage, atLeast(1)).findByIdAndIsDeletedFalse(orderId);
    }

    @Test
    public void findStockOrderByIdNotFoundFailure() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> stockOrdersService.findOrderById(orderId));
        assertEquals("Order not found", exception.getMessage());
    }

    @Test
    public void deleteStockOrderByIdSuccess() {
        // Arrange
        when(stockOrdersStorage.findById(orderId)).thenReturn(Optional.of(stockOrder));
        doNothing().when(stockOrder).setDeleted(true);
        when(stockOrdersStorage.save(stockOrder)).thenReturn(stockOrder);

        // Act and Assert
        assertDoesNotThrow(() -> stockOrdersService.deleteOrderById(orderId));
        verify(stockOrder, times(1)).setDeleted(true);
        verify(stockOrdersStorage, times(1)).save(stockOrder);
    }

    @Test
    public void restoreStockOrderByIdSuccess() {
        // Arrange
        when(stockOrdersStorage.findById(orderId)).thenReturn(Optional.of(stockOrder));
        doNothing().when(stockOrder).setDeleted(false);
        when(stockOrdersStorage.save(stockOrder)).thenReturn(stockOrder);
        when(stockOrderMapper.toDTO(stockOrder)).thenReturn(stockOrderResponseDTO);

        // Act
        StockOrderResponseDTO result = stockOrdersService.restoreOrderById(orderId);

        // Assert
        assertNotNull(result);
        verify(stockOrder, times(1)).setDeleted(false);
        verify(stockOrdersStorage, times(1)).save(stockOrder);
    }

    @Test
    public void approveStockOrderSuccess() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(stockOrder));
        when(stockOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).approve(stockOrder);
        when(stockOrdersStorage.save(stockOrder)).thenReturn(stockOrder);
        when(stockOrderMapper.toDTO(stockOrder)).thenReturn(stockOrderResponseDTO);

        // Act
        StockOrderResponseDTO result = stockOrdersService.approveOrder(orderId);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).approve(stockOrder);
        verify(stockOrdersStorage, times(1)).save(stockOrder);
    }

    @Test
    public void approveStockOrderNotFoundFailure() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> stockOrdersService.approveOrder(orderId));
        assertEquals("Order not found", exception.getMessage());
    }

    @Test
    public void cancelStockOrderSuccess() {
        // Arrange
        String cancellationReason = "Client request";
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(stockOrder));
        when(stockOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).cancel(stockOrder, cancellationReason);
        when(stockOrdersStorage.save(stockOrder)).thenReturn(stockOrder);
        when(stockOrderMapper.toDTO(stockOrder)).thenReturn(stockOrderResponseDTO);

        // Act
        StockOrderResponseDTO result = stockOrdersService.cancelOrder(orderId, cancellationReason);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).cancel(stockOrder, cancellationReason);
        verify(stockOrdersStorage, times(1)).save(stockOrder);
    }

    @Test
    public void cancelStockOrderNotFoundFailure() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> stockOrdersService.cancelOrder(orderId, "Some reason"));
        assertEquals("Order not found", exception.getMessage());
    }

    @Test
    public void payStockOrderSuccess() throws Exception {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(stockOrder));
        when(stockOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).pay(stockOrder);
        when(stockOrdersStorage.save(stockOrder)).thenReturn(stockOrder);
        when(stockOrderMapper.toDTO(stockOrder)).thenReturn(stockOrderResponseDTO);

        // Act
        StockOrderResponseDTO result = stockOrdersService.payOrder(orderId);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).pay(stockOrder);
        verify(stockOrdersStorage, times(1)).save(stockOrder);
        verify(outboxEventsStorage, times(1)).save(any());
    }

    @Test
    public void payStockOrderNotFoundFailure() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> stockOrdersService.payOrder(orderId));
        assertEquals("Order not found", exception.getMessage());
    }

    @Test
    public void completeStockOrderSuccess() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(stockOrder));
        when(stockOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).complete(stockOrder);
        when(stockOrdersStorage.save(stockOrder)).thenReturn(stockOrder);
        when(stockOrderMapper.toDTO(stockOrder)).thenReturn(stockOrderResponseDTO);

        // Act
        StockOrderResponseDTO result = stockOrdersService.completeOrder(orderId);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).complete(stockOrder);
        verify(stockOrdersStorage, times(1)).save(stockOrder);
    }

    @Test
    public void readyStockOrderSuccess() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(stockOrder));
        when(stockOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).ready(stockOrder);
        when(stockOrdersStorage.save(stockOrder)).thenReturn(stockOrder);
        when(stockOrderMapper.toDTO(stockOrder)).thenReturn(stockOrderResponseDTO);

        // Act
        StockOrderResponseDTO result = stockOrdersService.readyOrder(orderId);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).ready(stockOrder);
        verify(stockOrdersStorage, times(1)).save(stockOrder);
    }

    @Test
    public void awaitPaymentStockOrderSuccess() {
        // Arrange
        when(stockOrdersStorage.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(stockOrder));
        when(stockOrder.getState()).thenReturn(orderState);
        doNothing().when(orderState).awaitPayment(stockOrder);
        when(stockOrdersStorage.save(stockOrder)).thenReturn(stockOrder);
        when(stockOrderMapper.toDTO(stockOrder)).thenReturn(stockOrderResponseDTO);

        // Act
        StockOrderResponseDTO result = stockOrdersService.awaitPaymentOrder(orderId);

        // Assert
        assertNotNull(result);
        verify(orderState, times(1)).awaitPayment(stockOrder);
        verify(stockOrdersStorage, times(1)).save(stockOrder);
    }
}