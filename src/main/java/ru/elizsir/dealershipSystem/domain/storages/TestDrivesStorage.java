package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TestDrivesStorage {
    TestDriveRequest save(TestDriveRequest request);
    void deleteById(UUID id);
    Optional<TestDriveRequest> findById(UUID id);
    List<TestDriveRequest> findAll();
}