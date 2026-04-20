package ru.elizsir.dealershipSystem.application.services;

import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import ru.elizsir.dealershipSystem.application.contracts.CatalogService;
import ru.elizsir.dealershipSystem.application.contracts.TestDrivesService;
import ru.elizsir.dealershipSystem.application.contracts.models.CarFilterParameters;
import ru.elizsir.dealershipSystem.application.contracts.models.OrderFilterParameters;
import ru.elizsir.dealershipSystem.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.CarRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.OrderResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.TestDriveResponseDTO;
import ru.elizsir.dealershipSystem.application.mapping.CarMapper;
import ru.elizsir.dealershipSystem.application.mapping.CarFilterMapper;
import ru.elizsir.dealershipSystem.application.mapping.TestDriveRequestMapper;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarBuilder;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.exceptions.TestDriveBookingException;
import ru.elizsir.dealershipSystem.domain.storages.*;
import ru.elizsir.dealershipSystem.infrastructure.CarSpecifications;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class TestDrivesServiceImpl implements TestDrivesService {

    private final CarFilterMapper filterMapper;
    private final CarSpecifications carSpecifications;
    private final TestDrivesStorage testDrivesStorage;
    private final CarsStorage carsStorage;
    private final TestDriveRequestMapper testDriveRequestMapper;
    private final CarMapper carMapper;
    private final CatalogService catalogService;

    @Override
    public boolean isTestDriveOwner(UUID testDriveRequestId, Authentication authentication){
        UUID userId = UUID.fromString(authentication.getName());
        TestDriveResponseDTO testDrive = findTestDriveRequestById(testDriveRequestId);
        return testDrive.getClientId().equals(userId);
    }

    @Override
    public TestDriveResponseDTO createTestDriveRequest(UUID clientId, TestDriveRequestDTO testDriveRequestDTO){

        Optional<Car> car = carsStorage.findById(testDriveRequestDTO.getCarId());

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drives");
        }

        List<TestDriveRequest> requests = testDrivesStorage.findAll();

        for (TestDriveRequest request : requests){
            if (request.getCar().equals(car.get())){
                if (Math.abs(Duration.between(request.getStartTime(), testDriveRequestDTO.getStartTime()).toMinutes()) <= 30){
                    throw new TestDriveBookingException("This car is not free on this time");
                }
            }
        }

        TestDriveRequest testDriveRequest = testDriveRequestMapper.toModel(testDriveRequestDTO, clientId, car.get(), null);

        TestDriveRequest result = testDrivesStorage.save(testDriveRequest);

        return testDriveRequestMapper.toDTO(testDrivesStorage.findById(result.getId()).get());
    }

    @Override
    public TestDriveResponseDTO updateTestDriveRequest(UUID id, TestDriveRequestDTO testDriveRequestDTO){

        Optional<Car> car = carsStorage.findById(testDriveRequestDTO.getCarId());

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drives");
        }

        List<TestDriveRequest> requests = testDrivesStorage.findAll();

        for (TestDriveRequest request : requests){
            if (request.getCar().equals(car.get())){
                if (Math.abs(Duration.between(request.getStartTime(), testDriveRequestDTO.getStartTime()).toMinutes()) <= 30){
                    throw new TestDriveBookingException("This car is not free on this time");
                }
            }
        }

        TestDriveResponseDTO testDriveResponseDTO = findTestDriveRequestById(id);

        TestDriveRequest testDriveRequest = testDriveRequestMapper.toModel(testDriveRequestDTO, testDriveResponseDTO.getClientId(), car.get(), id);

        if (id != null){
            if (testDrivesStorage.findById(id).isEmpty()){
                throw new SearchException("Test drive request not found");
            } else{
                testDriveRequest = TestDriveRequest.builder()
                        .id(id)
                        .createdAt(testDrivesStorage.findById(id).get().getCreatedAt())
                        .isDeleted(testDrivesStorage.findById(id).get().isDeleted())
                        .car(testDriveRequest.getCar())
                        .startTime(testDriveRequest.getStartTime())
                        .clientId(testDriveRequest.getClientId())
                        .build();
            }
        }

        TestDriveRequest result = testDrivesStorage.save(testDriveRequest);

        return testDriveRequestMapper.toDTO(testDrivesStorage.findById(result.getId()).get());
    }

    @Override
    public List<TestDriveResponseDTO> findAllTestDriveRequests(Authentication authentication){
        List<TestDriveRequest> testDriveRequests = testDrivesStorage.findAll();

        if (authentication.getAuthorities().stream()
                .noneMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER") ||
                        authority.getAuthority().equals("ROLE_WAREHOUSE_ADMIN") ||
                        authority.getAuthority().equals("ROLE_SYSTEM_ADMIN"))){
            testDriveRequests = testDriveRequests.stream().filter(order -> order.getClientId().equals(UUID.fromString(authentication.getName()))).toList();
        }


        return testDriveRequests.stream().map(testDriveRequestMapper::toDTO).toList();
    }

    @Override
    public TestDriveResponseDTO findTestDriveRequestById(UUID id){
        if (testDrivesStorage.findById(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        return testDriveRequestMapper.toDTO(testDrivesStorage.findById(id).get());
    }

    @Override
    public void deleteTestDriveRequestById(UUID id){
        if (testDrivesStorage.findById(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        TestDriveRequest testDriveRequest = testDrivesStorage.findById(id).get();
        testDriveRequest.setDeleted(true);

        testDrivesStorage.save(testDriveRequest);
    }

    @Override
    public TestDriveResponseDTO restoreTestDriveRequestById(UUID id){
        if (testDrivesStorage.findById(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        TestDriveRequest testDriveRequest = testDrivesStorage.findById(id).get();
        testDriveRequest.setDeleted(false);

        return testDriveRequestMapper.toDTO(testDrivesStorage.save(testDriveRequest));
    }


    @Override
    public CarResponseDTO addCarForTestDrive(UUID id){

        Optional<Car> car = carsStorage.findById(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        return catalogService.updateCar(id, new CarRequestDTO(car.get().getCarModel().getId(), car.get().getFuel()
                .name(), car.get().getVehicleDrive().name(), "test_drive", car.get().getCost().getCost(),
                car.get().getColor().name(), car.get().getWheels().getId(), car.get().getTransmission().getId(),
                car.get().getRudder().getId(), car.get().getInterior().getId()));
    }

    @Override
    public void deleteCarForTestDriveById(UUID id){
        Optional<Car> car = carsStorage.findById(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drive");
        }

        Car newCar = new CarBuilder()
                .withCarModel(car.get().getCarModel())
                .withVehicleDrive(car.get().getVehicleDrive())
                .withTransmission(car.get().getTransmission())
                .withRudder(car.get().getRudder())
                .withInterior(car.get().getInterior())
                .withCreatedAt(car.get().getCreatedAt())
                .withCarTarget(CarTarget.STOCK)
                .withId(car.get().getId())
                .withFuel(car.get().getFuel())
                .withWheels(car.get().getWheels())
                .withIsDeleted(car.get().isDeleted())
                .withColor(car.get().getColor())
                .build();
        carsStorage.save(newCar);
    }

    @Override
    public List<CarResponseDTO> findAllCarsForTestDrives(CarFilterRequestDTO carFilterDTO){
        List<String> targets = new ArrayList<>();
        targets.add("TEST_DRIVE");

        CarFilterRequestDTO newCarFilterDTO = new CarFilterRequestDTO(carFilterDTO.getMinCost(), carFilterDTO.getMaxCost(),
                carFilterDTO.getBrands(), carFilterDTO.getModels(), carFilterDTO.getBodies(), carFilterDTO.getFuels(),
                carFilterDTO.getMinPower(), carFilterDTO.getMaxPower(), carFilterDTO.getMinEngineCapacity(),
                carFilterDTO.getMaxEngineCapacity(), carFilterDTO.getVehicleDrives(), carFilterDTO.getTransmissions(),
                targets, carFilterDTO.getColors());

        CarFilterParameters filterParameters = filterMapper.toModel(newCarFilterDTO);

        List<Car> cars = carsStorage.findAll(carSpecifications.filter(filterParameters));

        return cars.stream().map(carMapper::toDTO).toList();
    }

    @Override
    public CarResponseDTO findCarForTestDriveById(UUID id){
        Optional<Car> car = carsStorage.findById(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drive");
        }

        return carMapper.toDTO(car.get());
    }
}