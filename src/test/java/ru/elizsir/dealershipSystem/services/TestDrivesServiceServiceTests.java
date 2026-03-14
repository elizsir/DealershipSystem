package ru.elizsir.dealershipSystem.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.elizsir.dealershipSystem.application.contracts.TestDrivesService;
import ru.elizsir.dealershipSystem.application.dto.CarDTO;
import ru.elizsir.dealershipSystem.application.dto.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.application.mapping.CarMapper;
import ru.elizsir.dealershipSystem.application.mapping.TestDriveRequestMapper;
import ru.elizsir.dealershipSystem.application.services.TestDrivesServiceImpl;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.UserRole;
import ru.elizsir.dealershipSystem.domain.exceptions.TestDriveBookingException;
import ru.elizsir.dealershipSystem.domain.storages.*;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
    private CarDTO carDTO;

    @BeforeEach
    public void initialization(){
        testDrivesService = new TestDrivesServiceImpl(testDrivesStorage, carsStorage, usersStorage, testDriveRequestMapper, carMapper, carModelsStorage, sparePartsStorage);
    }

    @Test
    public void shouldAddTestDriveRequestSuccess(){
        // Arrange
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(clientId, carId, LocalDateTime.MIN, null, null, null, false);
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(usersStorage.findById(clientId)).thenReturn(Optional.of(client));
        when(client.getRole()).thenReturn(UserRole.CLIENT);
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);

        List<TestDriveRequest> requests = new ArrayList<>();
        TestDriveRequest existingRequest = new TestDriveRequest(client, car, LocalDateTime.MIN.plusMinutes(120));
        requests.add(existingRequest);
        when(testDrivesStorage.findAll()).thenReturn(requests);

        TestDriveRequest mappedRequest = new TestDriveRequest(client, car, LocalDateTime.MIN.plusMinutes(150));
        when(testDriveRequestMapper.toModel(testDriveRequestDTO, client, car))
                .thenReturn(mappedRequest);

        // Act and Assert
        assertDoesNotThrow(() -> testDrivesService.saveTestDriveRequest(testDriveRequestDTO));
    }

    @Test
    public void shouldAddTestDriveRequestBusyCarFailure(){
        // Arrange
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(clientId, carId, LocalDateTime.MIN, null, null, null, false);
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(usersStorage.findById(clientId)).thenReturn(Optional.of(client));
        when(client.getRole()).thenReturn(UserRole.CLIENT);
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
        List<TestDriveRequest> requests = new ArrayList<>();
        requests.add(new TestDriveRequest(client, car, LocalDateTime.MIN.plusMinutes(10)));
        when(testDrivesStorage.findAll()).thenReturn(requests);

        // Act and Assert
        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class, () -> testDrivesService.saveTestDriveRequest(testDriveRequestDTO));
    }

    @Test
    public void shouldAddTestDriveRequestWithoutClientFailure(){
        // Arrange
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(clientId, carId, LocalDateTime.MIN, null, null, null, false);
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(usersStorage.findById(clientId)).thenReturn(Optional.of(client));
        when(client.getRole()).thenReturn(UserRole.MANAGER);

        // Act and Assert
        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class, () -> testDrivesService.saveTestDriveRequest(testDriveRequestDTO));
    }

    @Test
    public void shouldAddTestDriveRequestWithoutCarFailure(){
        // Arrange
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(clientId, carId, LocalDateTime.MIN, null, null, null, false);
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(usersStorage.findById(clientId)).thenReturn(Optional.of(client));
        when(client.getRole()).thenReturn(UserRole.CLIENT);
        when(car.getTarget()).thenReturn(CarTarget.FREE);

        // Act and Assert
        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class, () -> testDrivesService.saveTestDriveRequest(testDriveRequestDTO));
    }

    @Test
    public void shouldAddForCarTestDriveSuccess(){
        // Arrange
        UUID carModelId = UUID.randomUUID();
        UUID wheelsId = UUID.randomUUID();
        UUID transmissionId = UUID.randomUUID();
        UUID rudderId = UUID.randomUUID();
        UUID interiorId = UUID.randomUUID();

        when(carDTO.getCarModelId()).thenReturn(carModelId);
        when(carDTO.getWheelsId()).thenReturn(wheelsId);
        when(carDTO.getTransmissionId()).thenReturn(transmissionId);
        when(carDTO.getRudderId()).thenReturn(rudderId);
        when(carDTO.getInteriorId()).thenReturn(interiorId);

        CarModel carModel = mock(CarModel.class);
        SparePart wheels = mock(SparePart.class);
        SparePart transmission = mock(SparePart.class);
        SparePart rudder = mock(SparePart.class);
        SparePart interior = mock(SparePart.class);

        when(carModelsStorage.findById(carModelId)).thenReturn(Optional.of(carModel));
        when(sparePartsStorage.findById(wheelsId)).thenReturn(Optional.of(wheels));
        when(sparePartsStorage.findById(transmissionId)).thenReturn(Optional.of(transmission));
        when(sparePartsStorage.findById(rudderId)).thenReturn(Optional.of(rudder));
        when(sparePartsStorage.findById(interiorId)).thenReturn(Optional.of(interior));

        when(carMapper.toModel(eq(carDTO), eq(carModel), eq(wheels), eq(transmission), eq(interior), eq(rudder)))
                .thenReturn(car);
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);

        // Act and Assert
        assertDoesNotThrow(() -> testDrivesService.saveCarForTestDrive(carDTO));
    }

    @Test
    public void shouldAddNotCarForTestDriveFailure() {
        // Arrange
        UUID carModelId = UUID.randomUUID();
        UUID wheelsId = UUID.randomUUID();
        UUID transmissionId = UUID.randomUUID();
        UUID rudderId = UUID.randomUUID();
        UUID interiorId = UUID.randomUUID();

        when(carDTO.getCarModelId()).thenReturn(carModelId);
        when(carDTO.getWheelsId()).thenReturn(wheelsId);
        when(carDTO.getTransmissionId()).thenReturn(transmissionId);
        when(carDTO.getRudderId()).thenReturn(rudderId);
        when(carDTO.getInteriorId()).thenReturn(interiorId);

        CarModel carModel = mock(CarModel.class);
        SparePart wheels = mock(SparePart.class);
        SparePart transmission = mock(SparePart.class);
        SparePart rudder = mock(SparePart.class);
        SparePart interior = mock(SparePart.class);

        when(carModelsStorage.findById(carModelId)).thenReturn(Optional.of(carModel));
        when(sparePartsStorage.findById(wheelsId)).thenReturn(Optional.of(wheels));
        when(sparePartsStorage.findById(transmissionId)).thenReturn(Optional.of(transmission));
        when(sparePartsStorage.findById(rudderId)).thenReturn(Optional.of(rudder));
        when(sparePartsStorage.findById(interiorId)).thenReturn(Optional.of(interior));

        when(carMapper.toModel(eq(carDTO), eq(carModel), eq(wheels), eq(transmission), eq(interior), eq(rudder)))
                .thenReturn(car);
        when(car.getTarget()).thenReturn(CarTarget.FREE);

        // Act and Assert
        assertThrows(TestDriveBookingException.class,
                () -> testDrivesService.saveCarForTestDrive(carDTO));
    }

    @Test
    public void shouldDeleteCarForTestDriveSuccess() {
        // Arrange
        UUID carId = UUID.randomUUID();
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);

        // Act and Assert
        assertDoesNotThrow(() -> testDrivesService.deleteCarForTestDrive(carId));
    }

    @Test
    public void shouldDeleteNotCarForTestDriveFailure() {
        // Arrange
        UUID carId = UUID.randomUUID();
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(car.getTarget()).thenReturn(CarTarget.FREE);

        // Act and Assert
        assertThrows(TestDriveBookingException.class,
                () -> testDrivesService.deleteCarForTestDrive(carId));
    }

    @Test
    public void shouldFindCarForTestDriveSuccess() {
        // Arrange
        UUID carId = UUID.randomUUID();
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);

        // Act
        Car result = testDrivesService.findCarForTestDriveById(carId);

        // Assert
        assertEquals(car, result);
    }

    @Test
    public void shouldFindNotCarForTestDriveFailure() {
        // Arrange
        UUID carId = UUID.randomUUID();
        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
        when(car.getTarget()).thenReturn(CarTarget.FREE);

        // Act and Assert
        assertThrows(TestDriveBookingException.class,
                () -> testDrivesService.findCarForTestDriveById(carId));
    }

    @Test
    public void shouldFindAllCarsForTestDrives() {
        // Arrange
        Car freeCar = mock(Car.class);
        Car testDriveCar = mock(Car.class);
        Car productionCar = mock(Car.class);

        when(freeCar.getTarget()).thenReturn(CarTarget.FREE);
        when(testDriveCar.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
        when(productionCar.getTarget()).thenReturn(CarTarget.PRODUCTION);

        List<Car> allCars = new ArrayList<>();
        allCars.add(freeCar);
        allCars.add(testDriveCar);
        allCars.add(productionCar);
        when(carsStorage.findAll()).thenReturn(allCars);

        List<Car> expected = new ArrayList<>();
        expected.add(testDriveCar);

        // Act
        List<Car> result = testDrivesService.findAllCarsForTestDrives();

        // Assert
        assertEquals(expected, result);
    }
}