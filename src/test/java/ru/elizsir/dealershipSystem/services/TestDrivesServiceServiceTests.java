package ru.elizsir.dealershipSystem.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.elizsir.dealershipSystem.application.contracts.CatalogService;
import ru.elizsir.dealershipSystem.application.contracts.TestDrivesService;
import ru.elizsir.dealershipSystem.application.dto.request.CarRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.application.mapping.CarFilterMapper;
import ru.elizsir.dealershipSystem.application.mapping.CarMapper;
import ru.elizsir.dealershipSystem.application.mapping.TestDriveRequestMapper;
import ru.elizsir.dealershipSystem.application.services.TestDrivesServiceImpl;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.dealershipSystem.domain.enums.*;
import ru.elizsir.dealershipSystem.domain.exceptions.TestDriveBookingException;
import ru.elizsir.dealershipSystem.domain.storages.*;
import ru.elizsir.dealershipSystem.domain.users.User;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.infrastructure.CarSpecifications;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TestDrivesServiceServiceTests {
    private TestDrivesService testDrivesService;
    private UUID clientId = UUID.randomUUID();
    private UUID carId = UUID.randomUUID();

    @Mock
    public TestDrivesStorage testDrivesStorage;

    @Mock
    public CarsStorage carsStorage;

    @Mock
    public UsersStorage usersStorage;

    @Mock
    public TestDriveRequestMapper testDriveRequestMapper;

    @Mock
    public CatalogService catalogService;

    @Mock
    public CarMapper carMapper;

    @Mock
    public CarModelsStorage carModelsStorage;

    @Mock
    public SparePartsStorage sparePartsStorage;

    @Mock
    private User client;

    @Mock
    private Car car;

    @Mock
    private CarRequestDTO carDTO;

    @Mock
    private CarFilterMapper filterMapper;

    private CarSpecifications carSpecification;

    @BeforeEach
    public void initialization(){
        testDrivesService = new TestDrivesServiceImpl(filterMapper, carSpecification, testDrivesStorage, carsStorage, usersStorage, testDriveRequestMapper, carMapper, catalogService);
    }

    @Test
    public void shouldAddTestDriveRequestSuccess(){
        // Arrange
        UUID testDriveId = UUID.randomUUID();
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(clientId, carId, LocalDateTime.MIN);
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(usersStorage.findById(clientId)).thenReturn(Optional.of(client));
        when(client.getRole()).thenReturn(UserRole.CLIENT);
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);

        List<TestDriveRequest> requests = new ArrayList<>();
        TestDriveRequest existingRequest = new TestDriveRequest(client, car, LocalDateTime.MIN.plusMinutes(120));
        requests.add(existingRequest);
        when(testDrivesStorage.findAll()).thenReturn(requests);

        TestDriveRequest mockRequest = mock(TestDriveRequest.class);
        when(testDriveRequestMapper.toModel(testDriveRequestDTO, client, car, null))
                .thenReturn(mockRequest);
        when(mockRequest.getId()).thenReturn(testDriveId);
        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.of(mockRequest));
        when(testDrivesStorage.save(mockRequest)).thenReturn(mockRequest);

        // Act and Assert
        assertDoesNotThrow(() -> testDrivesService.saveTestDriveRequest(null, testDriveRequestDTO));
    }

    @Test
    public void shouldAddTestDriveRequestBusyCarFailure(){
        // Arrange
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(clientId, carId, LocalDateTime.MIN);
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(usersStorage.findById(clientId)).thenReturn(Optional.of(client));
        when(client.getRole()).thenReturn(UserRole.CLIENT);
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
        List<TestDriveRequest> requests = new ArrayList<>();
        requests.add(new TestDriveRequest(client, car, LocalDateTime.MIN.plusMinutes(10)));
        when(testDrivesStorage.findAll()).thenReturn(requests);

        // Act and Assert
        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class, () -> testDrivesService.saveTestDriveRequest(null, testDriveRequestDTO));
    }

    @Test
    public void shouldAddTestDriveRequestWithoutClientFailure(){
        // Arrange
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(clientId, carId, LocalDateTime.MIN);
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(usersStorage.findById(clientId)).thenReturn(Optional.of(client));
        when(client.getRole()).thenReturn(UserRole.MANAGER);

        // Act and Assert
        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class, () -> testDrivesService.saveTestDriveRequest(null, testDriveRequestDTO));
    }

    @Test
    public void shouldAddTestDriveRequestWithoutCarFailure(){
        // Arrange
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(clientId, carId, LocalDateTime.MIN);
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(usersStorage.findById(clientId)).thenReturn(Optional.of(client));
        when(client.getRole()).thenReturn(UserRole.CLIENT);
        when(car.getTarget()).thenReturn(CarTarget.STOCK);

        // Act and Assert
        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class, () -> testDrivesService.saveTestDriveRequest(null, testDriveRequestDTO));
    }

    @Test
    public void shouldAddForCarTestDriveSuccess(){
        // Arrange
        CarModel carModel = mock(CarModel.class);
        SparePart wheels = mock(SparePart.class);
        SparePart transmission = mock(SparePart.class);
        SparePart rudder = mock(SparePart.class);
        SparePart interior = mock(SparePart.class);
        UUID carId = UUID.randomUUID();

        when(car.getCarModel()).thenReturn(carModel);
        when(car.getFuel()).thenReturn(Fuel.DIESEL);
        when(car.getVehicleDrive()).thenReturn(VehicleDrive.BACK);
        when(car.getCost()).thenReturn(new Cost(1000000.0));
        when(car.getColor()).thenReturn(CarColor.BLUE);
        when(car.getWheels()).thenReturn(wheels);
        when(car.getTransmission()).thenReturn(transmission);
        when(car.getRudder()).thenReturn(rudder);
        when(car.getInterior()).thenReturn(interior);

        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));

        // Act and Assert
        assertDoesNotThrow(() -> testDrivesService.saveCarForTestDrive(carId));
    }

    @Test
    public void shouldDeleteNotCarForTestDriveFailure() {
        // Arrange
        UUID carId = UUID.randomUUID();
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(car.getTarget()).thenReturn(CarTarget.STOCK);

        // Act and Assert
        assertThrows(TestDriveBookingException.class,
                () -> testDrivesService.deleteCarForTestDriveById(carId));
    }
}