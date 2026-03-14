package ru.elizsir.dealershipSystem.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.elizsir.dealershipSystem.application.contracts.OrdersService;
import ru.elizsir.dealershipSystem.application.dto.OrderDTO;
import ru.elizsir.dealershipSystem.application.mapping.OrderMapper;
import ru.elizsir.dealershipSystem.application.services.OrdersServiceImpl;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.OrderTarget;
import ru.elizsir.dealershipSystem.domain.enums.UserRole;
import ru.elizsir.dealershipSystem.domain.exceptions.AddOrderException;
import ru.elizsir.dealershipSystem.domain.exceptions.DomainValidationException;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.CarsStorage;
import ru.elizsir.dealershipSystem.domain.storages.OrdersStorage;
import ru.elizsir.dealershipSystem.domain.storages.UsersStorage;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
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

        ordersService = new OrdersServiceImpl(ordersStorage, usersStorage, carsStorage, orderMapper);
    }

    @Test
    public void createOrderStockSuccess(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, null, "created", null, null, false);
        Order mockOrder = mock(Order.class);

        when(orderMapper.toModel(
                eq(orderDTO),
                eq(client),
                eq(manager),
                eq(car),
                eq(OrderTarget.STOCK)
        )).thenReturn(mockOrder);

        when(car.getTarget()).thenReturn(CarTarget.FREE);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.saveOrder(orderDTO));
    }

    @Test
    public void createOrderStockWithoutClientFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, null, "created", null, null, false);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(manager));

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class, () -> ordersService.saveOrder(orderDTO));
    }

    @Test
    public void createOrderStockWithoutFreeCarFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, null, "created", null, null, false);
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.saveOrder(orderDTO));
    }

    @Test
    public void createOrderProductionSuccess(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, null, "created", null, null, false);
        Order mockOrder = mock(Order.class);

        when(orderMapper.toModel(
                eq(orderDTO),
                eq(client),
                eq(manager),
                eq(car),
                eq(OrderTarget.PRODUCTION)
        )).thenReturn(mockOrder);

        when(car.getTarget()).thenReturn(CarTarget.PRODUCTION);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.saveOrder(orderDTO));
    }

    @Test
    public void createProductionStockWithoutClientFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, null, "created", null, null, false);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(manager));

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class, () -> ordersService.saveOrder(orderDTO));
    }

    @Test
    public void createProductionStockWithoutProductionCarFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, null, "created", null, null, false);
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.saveOrder(orderDTO));
    }

    @Test
    public void updateOrderProductionSuccess(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, null, "created", null, null, false);
        Order mockOrder = mock(Order.class);

        when(orderMapper.toModel(
                eq(orderDTO),
                eq(client),
                eq(manager),
                eq(car),
                eq(OrderTarget.PRODUCTION)
        )).thenReturn(mockOrder);

        when(car.getTarget()).thenReturn(CarTarget.PRODUCTION);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.saveOrder(orderDTO));
    }

    @Test
    public void updateOrderStockSuccess(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, null, "created", null, null, false);
        Order mockOrder = mock(Order.class);

        when(orderMapper.toModel(
                eq(orderDTO),
                eq(client),
                eq(manager),
                eq(car),
                eq(OrderTarget.STOCK)
        )).thenReturn(mockOrder);

        when(car.getTarget()).thenReturn(CarTarget.FREE);
        when(usersStorage.findById(client.getId())).thenReturn(Optional.of(client));
        when(usersStorage.findById(manager.getId())).thenReturn(Optional.of(manager));
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.saveOrder(orderDTO));
    }
}
