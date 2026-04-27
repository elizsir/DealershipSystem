//package ru.elizsir.dealershipSystem.services;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import ru.elizsir.dealershipSystem.storageService.application.contracts.CatalogService;
//import ru.elizsir.dealershipSystem.orderService.application.contracts.OrdersService;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarRequestDTO;
//import ru.elizsir.dealershipSystem.orderService.application.dto.request.OrderRequestDTO;
//import ru.elizsir.dealershipSystem.orderService.application.dto.response.OrderResponseDTO;
//import ru.elizsir.dealershipSystem.orderService.application.mapping.OrderFilterMapper;
//import ru.elizsir.dealershipSystem.orderService.application.mapping.OrderMapper;
//import ru.elizsir.dealershipSystem.orderService.application.services.OrdersServiceImpl;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.Car;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModel;
//import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;
//import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates.BaseOrderState;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;
//import ru.elizsir.dealershipSystem.orderService.domain.enums.*;
//import ru.elizsir.dealershipSystem.orderService.domain.exceptions.AddOrderException;
//import ru.elizsir.dealershipSystem.orderService.domain.exceptions.SearchException;
//import ru.elizsir.dealershipSystem.storageService.domain.storages.CarsStorage;
//import ru.elizsir.dealershipSystem.orderService.domain.storages.OrdersStorage;
//import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;
//import ru.elizsir.dealershipSystem.orderService.infrastructure.OrderSpecifications;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.CarColor;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.CarTarget;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.Fuel;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.VehicleDrive;
//
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class OrdersServiceTests {
//
//    private final UUID clientId = UUID.randomUUID();
//    private final UUID managerId = UUID.randomUUID();
//    private final UUID orderId = UUID.randomUUID();
//    private final UUID carId = UUID.randomUUID();
//
//    private OrdersService ordersService;
//
//    @Mock
//    private OrdersStorage ordersStorage;
//
//    @Mock
//    private CarsStorage carsStorage;
//
//    @Mock
//    private OrderMapper orderMapper;
//
//    @Mock
//    private OrderFilterMapper orderFilterMapper;
//
//    @Mock
//    private OrderSpecifications orderSpecifications;
//
//    @Mock
//    private CatalogService catalogService;
//
//    @Mock
//    private Car car;
//
//    @Mock
//    private Order order;
//
//    @Mock
//    private BaseOrderState orderState;
//
//    @BeforeEach
//    public void initialization() {
//        ordersService = new OrdersServiceImpl(
//                ordersStorage,
//                carsStorage,
//                orderMapper,
//                orderFilterMapper,
//                catalogService,
//                orderSpecifications
//        );
//    }
//
//    @Test
//    public void createOrderStockSuccess() {
//        // Arrange
//        OrderRequestDTO orderDTO = new OrderRequestDTO(carId);
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(car.getTarget()).thenReturn(CarTarget.STOCK);
//        when(orderMapper.toModel(eq(orderDTO), eq(clientId), eq(null), eq(car), eq(OrderTarget.STOCK), eq(null)))
//                .thenReturn(order);
//        when(ordersStorage.save(order)).thenReturn(order);
//        when(order.getId()).thenReturn(orderId);
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.createOrder(clientId, orderDTO));
//        verify(ordersStorage, times(1)).save(order);
//    }
//
//    @Test
//    public void createOrderProductionSuccess() {
//        // Arrange
//        OrderRequestDTO orderDTO = new OrderRequestDTO(carId);
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(car.getTarget()).thenReturn(CarTarget.PRODUCTION);
//        when(orderMapper.toModel(eq(orderDTO), eq(clientId), eq(null), eq(car), eq(OrderTarget.PRODUCTION), eq(null)))
//                .thenReturn(order);
//        when(ordersStorage.save(order)).thenReturn(order);
//        when(order.getId()).thenReturn(orderId);
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.createOrder(clientId, orderDTO));
//        verify(ordersStorage, times(1)).save(order);
//    }
//
//    @Test
//    public void createOrderWithNonExistentCarFailure() {
//        // Arrange
//        OrderRequestDTO orderDTO = new OrderRequestDTO(carId);
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> ordersService.createOrder(clientId, orderDTO));
//        assertEquals("Car not found", exception.getMessage());
//        verify(ordersStorage, never()).save(any());
//    }
//
//    @Test
//    public void createOrderWithInvalidCarTargetFailure() {
//        // Arrange
//        OrderRequestDTO orderDTO = new OrderRequestDTO(carId);
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
//
//        // Act and Assert
//        AddOrderException exception = assertThrows(AddOrderException.class,
//                () -> ordersService.createOrder(clientId, orderDTO));
//        assertEquals("Can not place an order for this car", exception.getMessage());
//        verify(ordersStorage, never()).save(any());
//    }
//
//    @Test
//    public void updateOrderWithNonExistentCarFailure() {
//        // Arrange
//        OrderRequestDTO orderDTO = new OrderRequestDTO(carId);
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> ordersService.updateOrder(orderId, orderDTO));
//        assertEquals("Car not found", exception.getMessage());
//    }
//
//    @Test
//    public void updateOrderWithNonExistentOrderFailure() {
//        // Arrange
//        OrderRequestDTO orderDTO = new OrderRequestDTO(carId);
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(car.getTarget()).thenReturn(CarTarget.STOCK);
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> ordersService.updateOrder(orderId, orderDTO));
//        assertEquals("Order not found", exception.getMessage());
//    }
//
//    @Test
//    public void findOrderByIdSuccess() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//        when(orderMapper.toDTO(order)).thenReturn(mock(OrderResponseDTO.class));
//
//        // Act
//        OrderResponseDTO result = ordersService.findOrderById(orderId);
//
//        // Assert
//        assertNotNull(result);
//        verify(ordersStorage, atLeast(1)).findById(orderId);
//    }
//
//    @Test
//    public void findOrderByIdNotFoundFailure() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> ordersService.findOrderById(orderId));
//        assertEquals("Order not found", exception.getMessage());
//    }
//
//    @Test
//    public void deleteOrderByIdSuccess() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//        doNothing().when(order).setDeleted(true);
//        when(ordersStorage.save(order)).thenReturn(order);
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.deleteOrderById(orderId));
//        verify(order, times(1)).setDeleted(true);
//        verify(ordersStorage, times(1)).save(order);
//    }
//
//    @Test
//    public void deleteOrderByIdNotFoundFailure() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> ordersService.deleteOrderById(orderId));
//        assertEquals("Order not found", exception.getMessage());
//        verify(ordersStorage, never()).save(any());
//    }
//
//    @Test
//    public void restoreOrderByIdSuccess() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//        doNothing().when(order).setDeleted(false);
//        when(ordersStorage.save(order)).thenReturn(order);
//        when(orderMapper.toDTO(order)).thenReturn(mock(OrderResponseDTO.class));
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.restoreOrderById(orderId));
//        verify(order, times(1)).setDeleted(false);
//        verify(ordersStorage, times(1)).save(order);
//    }
//
//    @Test
//    public void restoreOrderByIdNotFoundFailure() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> ordersService.restoreOrderById(orderId));
//        assertEquals("Order not found", exception.getMessage());
//    }
//
//    @Test
//    public void acceptOrderSuccess() {
//        // Arrange
//        Order existingOrder = mock(Order.class);
//        Order updatedOrder = mock(Order.class);
//
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(existingOrder));
//        when(ordersStorage.save(any(Order.class))).thenReturn(updatedOrder);
//        when(orderMapper.toDTO(updatedOrder)).thenReturn(mock(OrderResponseDTO.class));
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.acceptOrder(managerId, orderId));
//        verify(ordersStorage, times(1)).save(any(Order.class));
//    }
//
//    @Test
//    public void acceptOrderNotFoundFailure() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> ordersService.acceptOrder(managerId, orderId));
//        assertEquals("Order not found", exception.getMessage());
//    }
//
//    @Test
//    public void approveOrderSuccess() {
//        // Arrange
//        CarModel carModel = mock(CarModel.class);
//        when(carModel.getId()).thenReturn(UUID.randomUUID());
//
//        when(car.getCarModel()).thenReturn(carModel);
//        when(car.getId()).thenReturn(carId);
//        when(car.getFuel()).thenReturn(Fuel.DIESEL);
//        when(car.getVehicleDrive()).thenReturn(VehicleDrive.BACK);
//        when(car.getCost()).thenReturn(new Cost(10000.0));
//        when(car.getColor()).thenReturn(CarColor.PINK);
//
//        SparePart wheels = mock(SparePart.class);
//        SparePart transmission = mock(SparePart.class);
//        SparePart rudder = mock(SparePart.class);
//        SparePart interior = mock(SparePart.class);
//
//        when(wheels.getId()).thenReturn(UUID.randomUUID());
//        when(transmission.getId()).thenReturn(UUID.randomUUID());
//        when(rudder.getId()).thenReturn(UUID.randomUUID());
//        when(interior.getId()).thenReturn(UUID.randomUUID());
//
//        when(car.getWheels()).thenReturn(wheels);
//        when(car.getTransmission()).thenReturn(transmission);
//        when(car.getRudder()).thenReturn(rudder);
//        when(car.getInterior()).thenReturn(interior);
//
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//        when(order.getState()).thenReturn(orderState);
//        doNothing().when(orderState).approve(order);
//        when(ordersStorage.save(order)).thenReturn(order);
//        when(orderMapper.toDTO(order)).thenReturn(mock(OrderResponseDTO.class));
//        when(order.getCar()).thenReturn(car);
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.approveOrder(orderId));
//        verify(catalogService, times(1)).updateCar(eq(carId), any(CarRequestDTO.class));
//        verify(orderState, times(1)).approve(order);
//        verify(ordersStorage, times(1)).save(order);
//    }
//
//    @Test
//    public void approveOrderNotFoundFailure() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> ordersService.approveOrder(orderId));
//        assertEquals("Order not found", exception.getMessage());
//    }
//
//    @Test
//    public void cancelOrderSuccess() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//        when(order.getState()).thenReturn(orderState);
//        doNothing().when(orderState).cancel(order);
//        when(ordersStorage.save(order)).thenReturn(order);
//        when(orderMapper.toDTO(order)).thenReturn(mock(OrderResponseDTO.class));
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.cancelOrder(orderId));
//        verify(orderState, times(1)).cancel(order);
//        verify(ordersStorage, times(1)).save(order);
//    }
//
//    @Test
//    public void cancelOrderNotFoundFailure() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> ordersService.cancelOrder(orderId));
//        assertEquals("Order not found", exception.getMessage());
//    }
//
//    @Test
//    public void payOrderSuccess() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//        when(order.getState()).thenReturn(orderState);
//        doNothing().when(orderState).pay(order);
//        when(ordersStorage.save(order)).thenReturn(order);
//        when(orderMapper.toDTO(order)).thenReturn(mock(OrderResponseDTO.class));
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.payOrder(orderId));
//        verify(orderState, times(1)).pay(order);
//        verify(ordersStorage, times(1)).save(order);
//    }
//
//    @Test
//    public void completeOrderSuccess() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//        when(order.getState()).thenReturn(orderState);
//        doNothing().when(orderState).complete(order);
//        when(ordersStorage.save(order)).thenReturn(order);
//        when(orderMapper.toDTO(order)).thenReturn(mock(OrderResponseDTO.class));
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.completeOrder(orderId));
//        verify(orderState, times(1)).complete(order);
//        verify(ordersStorage, times(1)).save(order);
//    }
//
//    @Test
//    public void readyOrderSuccess() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//        when(order.getState()).thenReturn(orderState);
//        doNothing().when(orderState).ready(order);
//        when(ordersStorage.save(order)).thenReturn(order);
//        when(orderMapper.toDTO(order)).thenReturn(mock(OrderResponseDTO.class));
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.readyOrder(orderId));
//        verify(orderState, times(1)).ready(order);
//        verify(ordersStorage, times(1)).save(order);
//    }
//
//    @Test
//    public void awaitPaymentOrderSuccess() {
//        // Arrange
//        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(order));
//        when(order.getState()).thenReturn(orderState);
//        doNothing().when(orderState).awaitPayment(order);
//        when(ordersStorage.save(order)).thenReturn(order);
//        when(orderMapper.toDTO(order)).thenReturn(mock(OrderResponseDTO.class));
//
//        // Act and Assert
//        assertDoesNotThrow(() -> ordersService.awaitPaymentOrder(orderId));
//        verify(orderState, times(1)).awaitPayment(order);
//        verify(ordersStorage, times(1)).save(order);
//    }
//}