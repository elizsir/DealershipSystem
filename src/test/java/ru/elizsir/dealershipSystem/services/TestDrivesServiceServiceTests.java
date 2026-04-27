//package ru.elizsir.dealershipSystem.services;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import ru.elizsir.dealershipSystem.storageService.application.contracts.CatalogService;
//import ru.elizsir.dealershipSystem.orderService.application.contracts.TestDrivesService;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarRequestDTO;
//import ru.elizsir.dealershipSystem.orderService.application.dto.request.TestDriveRequestDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarResponseDTO;
//import ru.elizsir.dealershipSystem.orderService.application.dto.response.TestDriveResponseDTO;
//import ru.elizsir.dealershipSystem.storageService.application.mapping.CarFilterMapper;
//import ru.elizsir.dealershipSystem.storageService.application.mapping.CarMapper;
//import ru.elizsir.dealershipSystem.orderService.application.mapping.TestDriveRequestMapper;
//import ru.elizsir.dealershipSystem.orderService.application.services.TestDrivesServiceImpl;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.Car;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModel;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;
//import ru.elizsir.dealershipSystem.orderService.domain.entities.testDrive.TestDriveRequest;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.CarColor;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.CarTarget;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.Fuel;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.VehicleDrive;
//import ru.elizsir.dealershipSystem.orderService.domain.exceptions.SearchException;
//import ru.elizsir.dealershipSystem.orderService.domain.exceptions.TestDriveBookingException;
//import ru.elizsir.dealershipSystem.storageService.domain.storages.CarsStorage;
//import ru.elizsir.dealershipSystem.orderService.domain.storages.TestDrivesStorage;
//import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;
//import ru.elizsir.dealershipSystem.storageService.infrastructure.CarSpecifications;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class TestDrivesServiceServiceTests {
//
//    private TestDrivesService testDrivesService;
//    private UUID clientId = UUID.randomUUID();
//    private UUID carId = UUID.randomUUID();
//    private UUID testDriveId = UUID.randomUUID();
//
//    @Mock
//    private TestDrivesStorage testDrivesStorage;
//
//    @Mock
//    private CarsStorage carsStorage;
//
//    @Mock
//    private TestDriveRequestMapper testDriveRequestMapper;
//
//    @Mock
//    private CatalogService catalogService;
//
//    @Mock
//    private CarMapper carMapper;
//
//    @Mock
//    private CarFilterMapper filterMapper;
//
//    @Mock
//    private CarSpecifications carSpecifications;
//
//    @Mock
//    private Car car;
//
//    @Mock
//    private TestDriveRequest testDriveRequest;
//
//    @Mock
//    private TestDriveResponseDTO testDriveResponseDTO;
//
//    @Mock
//    private CarResponseDTO carResponseDTO;
//
//    @BeforeEach
//    public void initialization() {
//        testDrivesService = new TestDrivesServiceImpl(
//                filterMapper,
//                carSpecifications,
//                testDrivesStorage,
//                carsStorage,
//                testDriveRequestMapper,
//                carMapper,
//                catalogService
//        );
//    }
//
//    @Test
//    public void shouldAddTestDriveRequestSuccess() {
//        // Arrange
//        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(carId, LocalDateTime.now().plusHours(2));
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
//        when(testDrivesStorage.findAll()).thenReturn(new ArrayList<>());
//        when(testDriveRequestMapper.toModel(testDriveRequestDTO, clientId, car, null))
//                .thenReturn(testDriveRequest);
//        when(testDrivesStorage.save(testDriveRequest)).thenReturn(testDriveRequest);
//        when(testDriveRequest.getId()).thenReturn(testDriveId);
//        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.of(testDriveRequest));
//        when(testDriveRequestMapper.toDTO(testDriveRequest)).thenReturn(testDriveResponseDTO);
//
//        // Act and Assert
//        assertDoesNotThrow(() -> testDrivesService.createTestDriveRequest(clientId, testDriveRequestDTO));
//        verify(testDrivesStorage, times(1)).save(testDriveRequest);
//    }
//
//    @Test
//    public void shouldAddTestDriveRequestBusyCarFailure() {
//        // Arrange
//        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
//        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(carId, startTime);
//
//        TestDriveRequest existingRequest = mock(TestDriveRequest.class);
//        when(existingRequest.getCar()).thenReturn(car);
//        when(existingRequest.getStartTime()).thenReturn(startTime.plusMinutes(10));
//
//        List<TestDriveRequest> requests = new ArrayList<>();
//        requests.add(existingRequest);
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
//        when(testDrivesStorage.findAll()).thenReturn(requests);
//
//        // Act and Assert
//        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class,
//                () -> testDrivesService.createTestDriveRequest(clientId, testDriveRequestDTO));
//        assertEquals("This car is not free on this time", exception.getMessage());
//        verify(testDrivesStorage, never()).save(any());
//    }
//
//    @Test
//    public void shouldAddTestDriveRequestWithoutCarFailure() {
//        // Arrange
//        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(carId, LocalDateTime.now().plusHours(1));
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(car.getTarget()).thenReturn(CarTarget.STOCK);
//
//        // Act and Assert
//        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class,
//                () -> testDrivesService.createTestDriveRequest(clientId, testDriveRequestDTO));
//        assertEquals("This car is not for test drives", exception.getMessage());
//        verify(testDrivesStorage, never()).save(any());
//    }
//
//    @Test
//    public void shouldAddTestDriveRequestCarNotFoundFailure() {
//        // Arrange
//        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(carId, LocalDateTime.now().plusHours(1));
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> testDrivesService.createTestDriveRequest(clientId, testDriveRequestDTO));
//        assertEquals("Car not found", exception.getMessage());
//        verify(testDrivesStorage, never()).save(any());
//    }
//
//    @Test
//    public void shouldAddCarForTestDriveSuccess() {
//        // Arrange
//        CarModel carModel = mock(CarModel.class);
//        SparePart wheels = mock(SparePart.class);
//        SparePart transmission = mock(SparePart.class);
//        SparePart rudder = mock(SparePart.class);
//        SparePart interior = mock(SparePart.class);
//
//        when(carModel.getId()).thenReturn(UUID.randomUUID());
//        when(wheels.getId()).thenReturn(UUID.randomUUID());
//        when(transmission.getId()).thenReturn(UUID.randomUUID());
//        when(rudder.getId()).thenReturn(UUID.randomUUID());
//        when(interior.getId()).thenReturn(UUID.randomUUID());
//
//        when(car.getCarModel()).thenReturn(carModel);
//        when(car.getFuel()).thenReturn(Fuel.DIESEL);
//        when(car.getVehicleDrive()).thenReturn(VehicleDrive.BACK);
//        when(car.getCost()).thenReturn(new Cost(1000000.0));
//        when(car.getColor()).thenReturn(CarColor.BLUE);
//        when(car.getWheels()).thenReturn(wheels);
//        when(car.getTransmission()).thenReturn(transmission);
//        when(car.getRudder()).thenReturn(rudder);
//        when(car.getInterior()).thenReturn(interior);
//
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(catalogService.updateCar(eq(carId), any(CarRequestDTO.class))).thenReturn(carResponseDTO);
//
//        // Act and Assert
//        assertDoesNotThrow(() -> testDrivesService.addCarForTestDrive(carId));
//        verify(catalogService, times(1)).updateCar(eq(carId), any(CarRequestDTO.class));
//    }
//
//    @Test
//    public void shouldAddCarForTestDriveCarNotFoundFailure() {
//        // Arrange
//        when(carsStorage.findById(carId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> testDrivesService.addCarForTestDrive(carId));
//        assertEquals("Car not found", exception.getMessage());
//        verify(catalogService, never()).updateCar(any(), any());
//    }
//
//    @Test
//    public void shouldDeleteNotCarForTestDriveFailure() {
//        // Arrange
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(car.getTarget()).thenReturn(CarTarget.STOCK);
//
//        // Act and Assert
//        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class,
//                () -> testDrivesService.deleteCarForTestDriveById(carId));
//        assertEquals("This car is not for test drive", exception.getMessage());
//        verify(carsStorage, never()).save(any());
//    }
//
//    @Test
//    public void shouldDeleteCarForTestDriveCarNotFoundFailure() {
//        // Arrange
//        when(carsStorage.findById(carId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> testDrivesService.deleteCarForTestDriveById(carId));
//        assertEquals("Car not found", exception.getMessage());
//    }
//
//    @Test
//    public void findTestDriveRequestByIdSuccess() {
//        // Arrange
//        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.of(testDriveRequest));
//        when(testDriveRequestMapper.toDTO(testDriveRequest)).thenReturn(testDriveResponseDTO);
//
//        // Act
//        testDrivesService.findTestDriveRequestById(testDriveId);
//
//        // Assert
//        verify(testDrivesStorage, atLeast(1)).findById(testDriveId);
//    }
//
//    @Test
//    public void findTestDriveRequestByIdNotFoundFailure() {
//        // Arrange
//        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> testDrivesService.findTestDriveRequestById(testDriveId));
//        assertEquals("Test drive request not found", exception.getMessage());
//    }
//
//    @Test
//    public void deleteTestDriveRequestByIdSuccess() {
//        // Arrange
//        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.of(testDriveRequest));
//        doNothing().when(testDriveRequest).setDeleted(true);
//        when(testDrivesStorage.save(testDriveRequest)).thenReturn(testDriveRequest);
//
//        // Act and Assert
//        assertDoesNotThrow(() -> testDrivesService.deleteTestDriveRequestById(testDriveId));
//        verify(testDriveRequest, times(1)).setDeleted(true);
//        verify(testDrivesStorage, times(1)).save(testDriveRequest);
//    }
//
//    @Test
//    public void deleteTestDriveRequestByIdNotFoundFailure() {
//        // Arrange
//        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> testDrivesService.deleteTestDriveRequestById(testDriveId));
//        assertEquals("Test drive request not found", exception.getMessage());
//    }
//
//    @Test
//    public void restoreTestDriveRequestByIdSuccess() {
//        // Arrange
//        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.of(testDriveRequest));
//        doNothing().when(testDriveRequest).setDeleted(false);
//        when(testDrivesStorage.save(testDriveRequest)).thenReturn(testDriveRequest);
//        when(testDriveRequestMapper.toDTO(testDriveRequest)).thenReturn(testDriveResponseDTO);
//
//        // Act and Assert
//        assertDoesNotThrow(() -> testDrivesService.restoreTestDriveRequestById(testDriveId));
//        verify(testDriveRequest, times(1)).setDeleted(false);
//        verify(testDrivesStorage, times(1)).save(testDriveRequest);
//    }
//
//    @Test
//    public void restoreTestDriveRequestByIdNotFoundFailure() {
//        // Arrange
//        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> testDrivesService.restoreTestDriveRequestById(testDriveId));
//        assertEquals("Test drive request not found", exception.getMessage());
//    }
//
//    @Test
//    public void findCarForTestDriveByIdSuccess() {
//        // Arrange
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(car.getTarget()).thenReturn(CarTarget.TEST_DRIVE);
//        when(carMapper.toDTO(car)).thenReturn(carResponseDTO);
//
//        // Act and Assert
//        assertDoesNotThrow(() -> testDrivesService.findCarForTestDriveById(carId));
//        verify(carMapper, times(1)).toDTO(car);
//    }
//
//    @Test
//    public void findCarForTestDriveByIdNotFoundFailure() {
//        // Arrange
//        when(carsStorage.findById(carId)).thenReturn(Optional.empty());
//
//        // Act and Assert
//        SearchException exception = assertThrows(SearchException.class,
//                () -> testDrivesService.findCarForTestDriveById(carId));
//        assertEquals("Car not found", exception.getMessage());
//    }
//
//    @Test
//    public void findCarForTestDriveByIdNotTestDriveFailure() {
//        // Arrange
//        when(carsStorage.findById(carId)).thenReturn(Optional.of(car));
//        when(car.getTarget()).thenReturn(CarTarget.STOCK);
//
//        // Act and Assert
//        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class,
//                () -> testDrivesService.findCarForTestDriveById(carId));
//        assertEquals("This car is not for test drive", exception.getMessage());
//    }
//}