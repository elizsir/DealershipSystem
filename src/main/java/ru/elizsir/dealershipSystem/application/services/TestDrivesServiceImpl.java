package ru.elizsir.dealershipSystem.application.services;

import lombok.AllArgsConstructor;
import ru.elizsir.dealershipSystem.application.contracts.TestDrivesService;
import ru.elizsir.dealershipSystem.application.dto.CarDTO;
import ru.elizsir.dealershipSystem.application.dto.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.application.mapping.CarMapper;
import ru.elizsir.dealershipSystem.application.mapping.TestDriveRequestMapper;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.UserRole;
import ru.elizsir.dealershipSystem.domain.exceptions.TestDriveBookingException;
import ru.elizsir.dealershipSystem.domain.storages.*;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class TestDrivesServiceImpl implements TestDrivesService {

    private final TestDrivesStorage testDrivesStorage;
    private final CarsStorage carsStorage;
    private final UsersStorage usersStorage;
    private final TestDriveRequestMapper testDriveRequestMapper;
    private final CarMapper carMapper;
    private final CarModelsStorage carModelsStorage;
    private final SparePartsStorage sparePartsStorage;

    @Override
    public void addTestDriveRequest(TestDriveRequestDTO testDriveRequestDTO){
        User client = usersStorage.findById(testDriveRequestDTO.getClientId());
        Car car = carsStorage.findById(testDriveRequestDTO.getCarId());

        if (client.getRole() != UserRole.CLIENT){
            throw new TestDriveBookingException("User is not a client");
        }

        if (car.getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drives");
        }

        List<TestDriveRequest> requests = testDrivesStorage.findAll();

        for (TestDriveRequest request : requests){
            if (request.getCar() == car){
                if (Math.abs(Duration.between(request.getStartTime(), testDriveRequestDTO.getStartTime()).toMinutes()) <= 30){
                    throw new TestDriveBookingException("This car is not free on this time");
                }
            }
        }

        TestDriveRequest request = testDriveRequestMapper.toModel(testDriveRequestDTO, client, car);
        testDrivesStorage.add(request);
    }

    @Override
    public List<TestDriveRequest> findAllTestDriveRequests(){
        return testDrivesStorage.findAll();
    }

    @Override
    public TestDriveRequest findTestDriveRequestBuId(UUID id){
        return testDrivesStorage.findById(id);
    }

    @Override
    public void deleteTestDriveRequest(UUID id){
        testDrivesStorage.delete(id);
    }

    @Override
    public void updateTestDriveRequest(TestDriveRequestDTO requestDTO){
        testDrivesStorage.delete(requestDTO.getRequestId());
        addTestDriveRequest(requestDTO);
    }


    @Override
    public void addCarForTestDrive(CarDTO carDTO){

        CarModel carModel = carModelsStorage.findById(carDTO.getCarModelId());
        SparePart wheels = sparePartsStorage.findByID(carDTO.getWheelsId());
        SparePart transmission = sparePartsStorage.findByID(carDTO.getTransmissionId());
        SparePart rudder = sparePartsStorage.findByID(carDTO.getRudderId());
        SparePart interior = sparePartsStorage.findByID(carDTO.getInteriorId());

        Car car = carMapper.toModel(carDTO, carModel, wheels, transmission, interior, rudder);

        if (car.getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drive");
        }

        carsStorage.add(car);
    }

    @Override
    public void deleteCarForTestDrive(UUID id){
        Car car = carsStorage.findById(id);

        if (car.getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drive");
        }

        carsStorage.delete(id);
    }

    @Override
    public List<Car> findAllCarsForTestDrives(){
        List<Car> cars = carsStorage.findAll();
        cars.removeIf(car -> car.getTarget() != CarTarget.TEST_DRIVE);
        return cars;
    }

    @Override
    public Car findCarForTestDrive(UUID id){
        Car car = carsStorage.findById(id);

        if (car.getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drive");
        }

        return car;
    }

    @Override
    public void updateCarForTestDrive(CarDTO carDTO){
        carsStorage.delete(carDTO.getCarId());
        addCarForTestDrive(carDTO);
    }

}