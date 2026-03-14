package ru.elizsir.dealershipSystem.application.contracts;

import ru.elizsir.dealershipSystem.application.dto.CarDTO;
import ru.elizsir.dealershipSystem.application.dto.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;

import java.util.List;
import java.util.UUID;

public interface TestDrivesService {
    TestDriveRequest saveTestDriveRequest(TestDriveRequestDTO testDriveRequestDTO);
    List<TestDriveRequest> findAllTestDriveRequests();
    TestDriveRequest findTestDriveRequestById(UUID id);
    void deleteTestDriveRequest(UUID id);

    Car saveCarForTestDrive(CarDTO carDTO);
    void deleteCarForTestDrive(UUID id);
    List<Car> findAllCarsForTestDrives();
    Car findCarForTestDriveById(UUID id);
}