package ru.elizsir.dealershipSystem.orderService.application.contracts;

import org.springframework.security.core.Authentication;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.orderService.application.dto.response.TestDriveResponseDTO;

import java.util.List;
import java.util.UUID;

public interface TestDrivesService {
    TestDriveResponseDTO createTestDriveRequest(UUID clientId, TestDriveRequestDTO testDriveRequestDTO);
    TestDriveResponseDTO updateTestDriveRequest(UUID id, TestDriveRequestDTO testDriveRequestDTO);
    void deleteTestDriveRequestById(UUID id);
    TestDriveResponseDTO restoreTestDriveRequestById(UUID id);
    List<TestDriveResponseDTO> findAllTestDriveRequests(Authentication authentication);
    TestDriveResponseDTO findTestDriveRequestById(UUID id);

    boolean isTestDriveOwner(UUID orderId, Authentication authentication);
}