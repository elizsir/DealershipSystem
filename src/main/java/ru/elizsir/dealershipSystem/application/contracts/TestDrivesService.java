package ru.elizsir.dealershipSystem.application.contracts;

import ru.elizsir.dealershipSystem.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.TestDriveResponseDTO;

import java.util.List;
import java.util.UUID;

public interface TestDrivesService {
    TestDriveResponseDTO saveTestDriveRequest(UUID id, TestDriveRequestDTO testDriveRequestDTO);
    void deleteTestDriveRequestById(UUID id);
    TestDriveResponseDTO restoreTestDriveRequestById(UUID id);
    List<TestDriveResponseDTO> findAllTestDriveRequests();
    TestDriveResponseDTO findTestDriveRequestById(UUID id);

    CarResponseDTO saveCarForTestDrive(UUID id);
    void deleteCarForTestDriveById(UUID id);
    List<CarResponseDTO> findAllCarsForTestDrives(CarFilterRequestDTO carFilterDTO);
    CarResponseDTO findCarForTestDriveById(UUID id);
}