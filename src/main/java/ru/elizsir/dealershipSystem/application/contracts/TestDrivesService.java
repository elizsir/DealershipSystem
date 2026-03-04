package ru.elizsir.dealershipSystem.application.contracts;

import ru.elizsir.dealershipSystem.application.dto.CarDTO;
import ru.elizsir.dealershipSystem.application.dto.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;

import java.util.List;
import java.util.UUID;

public interface TestDrivesService {
    void addTestDriveRequest(TestDriveRequestDTO testDriveRequestDTO);
    List<TestDriveRequest> findAllTestDriveRequests();
    TestDriveRequest findTestDriveRequestBuId(UUID id);
    void deleteTestDriveRequest(UUID id);
    void updateTestDriveRequest(TestDriveRequestDTO testDriveRequestDTO);
    void addCarForTestDrive(CarDTO carDTO);
    void deleteCarForTestDrive(UUID id);
    List<Car> findAllCarsForTestDrives();
    Car findCarForTestDrive(UUID id);
    void updateCarForTestDrive(CarDTO carDTO);
}