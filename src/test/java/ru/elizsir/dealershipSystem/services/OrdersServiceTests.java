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
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.UserRole;
import ru.elizsir.dealershipSystem.domain.exceptions.AddOrderException;
import ru.elizsir.dealershipSystem.domain.storages.CarsStorage;
import ru.elizsir.dealershipSystem.domain.storages.OrdersStorage;
import ru.elizsir.dealershipSystem.domain.storages.UsersStorage;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
        client = new User(UUID.randomUUID(), "client", "client", UserRole.CLIENT);
        manager = new User(UUID.randomUUID(), "manager", "manager", UserRole.MANAGER);
        ordersService = new OrdersServiceImpl(ordersStorage, usersStorage, carsStorage, orderMapper);
    }

    @Test
    public void createOrderStockSuccess(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "stock");
        when(car.getTarget()).thenReturn(CarTarget.FREE);
        when(usersStorage.findById(client.getId())).thenReturn(client);
        when(usersStorage.findById(manager.getId())).thenReturn(manager);
        when(carsStorage.findById(carId)).thenReturn(car);

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.addOrderStock(orderDTO));
    }

    @Test
    public void createNotOrderStockFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "production");

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.addOrderStock(orderDTO));
    }

    @Test
    public void createOrderStockWithoutClientFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "stock");
        when(usersStorage.findById(client.getId())).thenReturn(manager);

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.addOrderStock(orderDTO));
    }

    @Test
    public void createOrderStockWithoutFreeCarFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "stock");
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
        when(usersStorage.findById(client.getId())).thenReturn(client);
        when(usersStorage.findById(manager.getId())).thenReturn(manager);
        when(carsStorage.findById(carId)).thenReturn(car);

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.addOrderStock(orderDTO));
    }

    @Test
    public void createOrderProductionSuccess(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "production");
        when(car.getTarget()).thenReturn(CarTarget.PRODUCTION);
        when(usersStorage.findById(client.getId())).thenReturn(client);
        when(usersStorage.findById(manager.getId())).thenReturn(manager);
        when(carsStorage.findById(carId)).thenReturn(car);

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.addOrderProduction(orderDTO));
    }

    @Test
    public void createNotOrderProductionFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "stock");

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.addOrderProduction(orderDTO));
    }

    @Test
    public void createProductionStockWithoutClientFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "production");
        when(usersStorage.findById(client.getId())).thenReturn(manager);

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.addOrderProduction(orderDTO));
    }

    @Test
    public void createProductionStockWithoutProductionCarFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "production");
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
        when(usersStorage.findById(client.getId())).thenReturn(client);
        when(usersStorage.findById(manager.getId())).thenReturn(manager);
        when(carsStorage.findById(carId)).thenReturn(car);

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.addOrderProduction(orderDTO));
    }

    @Test
    public void updateOrderProductionSuccess(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "production");
        when(car.getTarget()).thenReturn(CarTarget.PRODUCTION);
        when(usersStorage.findById(client.getId())).thenReturn(client);
        when(usersStorage.findById(manager.getId())).thenReturn(manager);
        when(carsStorage.findById(carId)).thenReturn(car);

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.updateOrderProduction(orderDTO));
    }

    @Test
    public void updateNotOrderProductionFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "stock");

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.updateOrderProduction(orderDTO));
    }

    @Test
    public void updateOrderStockSuccess(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "stock");
        when(car.getTarget()).thenReturn(CarTarget.FREE);
        when(usersStorage.findById(client.getId())).thenReturn(client);
        when(usersStorage.findById(manager.getId())).thenReturn(manager);
        when(carsStorage.findById(carId)).thenReturn(car);

        // Act and Assert
        assertDoesNotThrow(() -> ordersService.updateOrderStock(orderDTO));
    }

    @Test
    public void updateOrderNotStockFailure(){
        // Arrange
        OrderDTO orderDTO = new OrderDTO(client.getId(), manager.getId(), carId, UUID.randomUUID(), "created", "production");

        // Act and Assert
        AddOrderException exception = assertThrows(AddOrderException.class, () -> ordersService.updateOrderStock(orderDTO));
    }
}
