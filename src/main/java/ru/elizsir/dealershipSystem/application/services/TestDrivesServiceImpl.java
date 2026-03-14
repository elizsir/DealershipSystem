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
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.exceptions.TestDriveBookingException;
import ru.elizsir.dealershipSystem.domain.storages.*;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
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
    public TestDriveRequest saveTestDriveRequest(TestDriveRequestDTO testDriveRequestDTO){
        Optional<User> client = usersStorage.findById(testDriveRequestDTO.getClientId());

        if (client.isEmpty()){
            throw new SearchException("Client not found");
        }

        Optional<Car> car = carsStorage.findById(testDriveRequestDTO.getCarId());

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (client.get().getRole() != UserRole.CLIENT){
            throw new TestDriveBookingException("User is not a client");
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

        TestDriveRequest request = testDriveRequestMapper.toModel(testDriveRequestDTO, client.get(), car.get());

        if (request.getId() != null && testDrivesStorage.findById(request.getId()).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        return testDrivesStorage.save(request);
    }

    @Override
    public List<TestDriveRequest> findAllTestDriveRequests(){
        return testDrivesStorage.findAll();
    }

    @Override
    public TestDriveRequest findTestDriveRequestById(UUID id){
        if (testDrivesStorage.findById(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        return testDrivesStorage.findById(id).get();
    }

    @Override
    public void deleteTestDriveRequest(UUID id){
        if (testDrivesStorage.findById(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        testDrivesStorage.deleteById(id);
    }


    @Override
    public Car saveCarForTestDrive(CarDTO carDTO){

        Optional<CarModel> carModel = carModelsStorage.findById(carDTO.getCarModelId());

        if (carModel.isEmpty()){
            throw new SearchException("Car model not found");
        }

        Optional<SparePart> wheels = sparePartsStorage.findById(carDTO.getWheelsId());

        if (wheels.isEmpty()){
            throw new SearchException("Wheels not found");
        }

        Optional<SparePart> transmission = sparePartsStorage.findById(carDTO.getTransmissionId());

        if (transmission.isEmpty()){
            throw new SearchException("Transmission not found");
        }

        Optional<SparePart> rudder = sparePartsStorage.findById(carDTO.getRudderId());

        if (rudder.isEmpty()){
            throw new SearchException("Rudder not found");
        }

        Optional<SparePart> interior = sparePartsStorage.findById(carDTO.getInteriorId());

        if (interior.isEmpty()){
            throw new SearchException("Interior not found");
        }

        Car car = carMapper.toModel(carDTO, carModel.get(), wheels.get(), transmission.get(), interior.get(), rudder.get());

        if (car.getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drive");
        }

        if (car.getId() != null && carsStorage.findById(car.getId()).isEmpty()){
            throw new SearchException("Car not found");
        }

        return carsStorage.save(car);
    }

    @Override
    public void deleteCarForTestDrive(UUID id){
        Optional<Car> car = carsStorage.findById(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drive");
        }

        carsStorage.deleteById(id);
    }

    @Override
    public List<Car> findAllCarsForTestDrives(){
        List<Car> cars = carsStorage.findAll();
        cars.removeIf(car -> car.getTarget() != CarTarget.TEST_DRIVE);
        return cars;
    }

    @Override
    public Car findCarForTestDriveById(UUID id){
        Optional<Car> car = carsStorage.findById(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drive");
        }

        return car.get();
    }
}