package ru.elizsir.dealershipSystem.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.elizsir.dealershipSystem.application.contracts.OrdersService;
import ru.elizsir.dealershipSystem.application.dto.request.OrderRequestDTO;
import ru.elizsir.dealershipSystem.application.mapping.OrderFilterMapper;
import ru.elizsir.dealershipSystem.application.mapping.OrderMapper;
import ru.elizsir.dealershipSystem.application.services.OrdersServiceImpl;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.OrderTarget;
import ru.elizsir.dealershipSystem.domain.enums.UserRole;
import ru.elizsir.dealershipSystem.domain.exceptions.AddOrderException;
import ru.elizsir.dealershipSystem.domain.storages.CarsStorage;
import ru.elizsir.dealershipSystem.domain.storages.OrdersStorage;
import ru.elizsir.dealershipSystem.domain.storages.UsersStorage;
import ru.elizsir.dealershipSystem.domain.users.User;
import ru.elizsir.dealershipSystem.infrastructure.OrderSpecifications;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrdersServiceTests {
    private User client;
    private User manager;
    private OrdersService ordersService;
    private UUID carId = UUID.randomUUID();

    @Mock
    private OrdersStorage ordersStorage;

    @Mock
    private UsersStorage usersStorage;

    @Mock
    private CarsStorage carsStorage;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderFilterMapper orderFilterMapper;

    @Mock
    private OrderSpecifications orderSpecifications;

    @Mock
    private Car car;


    @BeforeEach
    public void initialization(){
        client = User.builder()
                .name("client")
                .password("client")
                .role(UserRole.CLIENT)
                .id(UUID.randomUUID())
                .createdAt(Instant.now())
                .updatedAt(null)
                .isDeleted(false)
                .build();

        manager = User.builder()
                .name("manager")
                .password("manager")
                .role(UserRole.MANAGER)
                .id(UUID.randomUUID())
                .createdAt(Instant.now())
                .updatedAt(null)
                .isDeleted(false)
                .build();

        ordersService = new OrdersServiceImpl(ordersStorage, usersStorage, carsStorage, orderMapper, orderFilterMapper, orderSpecifications);
    }

    @Test
    public void createOrderStockSuccess(){
        // Arrange
        OrderRequestDTO orderDTO = new OrderRequestDTO(client.getId(), manager.getId(), carId);
        Order mockOrder = mock(Order.class);

        when(orderMapper.toModel(
                orderDTO,
                client,
                manager,
                car,
                OrderTarget.STOCK,
                null
        )).thenReturn(mockOrder);

        UUID orderId = UUID.randomUUID();

        when(mockOrder.getId()).thenReturn(orderId);
        when(car.getTarget()).thenReturn(CarTarget.STOCK);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(mockOrder));
        when(ordersStorage.save(mockOrder)).thenReturn(mockOrder);

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.saveOrder(null, orderDTO));
    }

    @Test
    public void createOrderStockWithoutClientFailure(){
        // Arrange
        OrderRequestDTO orderDTO = new OrderRequestDTO(client.getId(), manager.getId(), carId);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(manager));

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.saveOrder(null, orderDTO));
    }

    @Test
    public void createOrderStockWithoutFreeCarFailure(){
        // Arrange
        OrderRequestDTO orderDTO = new OrderRequestDTO(client.getId(), manager.getId(), carId);
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.saveOrder(null, orderDTO));
    }

    @Test
    public void createOrderProductionSuccess(){
        // Arrange
        OrderRequestDTO orderDTO = new OrderRequestDTO(client.getId(), manager.getId(), carId);
        Order mockOrder = mock(Order.class);
        UUID orderId = UUID.randomUUID();

        when(orderMapper.toModel(
                orderDTO,
                client,
                manager,
                car,
                OrderTarget.PRODUCTION,
                null
        )).thenReturn(mockOrder);

        when(mockOrder.getId()).thenReturn(orderId);
        when(car.getTarget()).thenReturn(CarTarget.PRODUCTION);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(mockOrder));
        when(ordersStorage.save(mockOrder)).thenReturn(mockOrder);

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.saveOrder(null, orderDTO));
    }

    @Test
    public void createProductionStockWithoutClientFailure(){
        // Arrange
        OrderRequestDTO orderDTO = new OrderRequestDTO(client.getId(), manager.getId(), carId);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(manager));

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.saveOrder(null, orderDTO));
    }

    @Test
    public void createProductionStockWithoutProductionCarFailure(){
        // Arrange
        OrderRequestDTO orderDTO = new OrderRequestDTO(client.getId(), manager.getId(), carId);
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.saveOrder(null, orderDTO));
    }

    @Test
    public void updateOrderProductionSuccess(){
        // Arrange
        OrderRequestDTO orderDTO = new OrderRequestDTO(client.getId(), manager.getId(), carId);
        Order mockOrder = mock(Order.class);
        UUID orderId = UUID.randomUUID();

        when(orderMapper.toModel(
                orderDTO,
                client,
                manager,
                car,
                OrderTarget.PRODUCTION,
                null
        )).thenReturn(mockOrder);

        when(mockOrder.getId()).thenReturn(orderId);
        when(car.getTarget()).thenReturn(CarTarget.PRODUCTION);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(ordersStorage.save(mockOrder)).thenReturn(mockOrder);
        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(mockOrder));

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.saveOrder(null, orderDTO));
    }

    @Test
    public void updateOrderStockSuccess(){
        // Arrange
        OrderRequestDTO orderDTO = new OrderRequestDTO(client.getId(), manager.getId(), carId);
        Order mockOrder = mock(Order.class);
        UUID orderId = UUID.randomUUID();

        when(orderMapper.toModel(
                orderDTO,
                client,
                manager,
                car,
                OrderTarget.STOCK,
                null
        )).thenReturn(mockOrder);

        when(mockOrder.getId()).thenReturn(orderId);
        when(car.getTarget()).thenReturn(CarTarget.STOCK);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(ordersStorage.save(mockOrder)).thenReturn(mockOrder);
        when(ordersStorage.findById(orderId)).thenReturn(Optional.of(mockOrder));

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.saveOrder(null, orderDTO));
    }
}