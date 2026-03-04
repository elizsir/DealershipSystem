package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;

import java.util.List;
import java.util.UUID;

public interface TestDrivesStorage {
    void add(TestDriveRequest request);
    void delete(UUID id);
    TestDriveRequest findById(UUID id);
    List<TestDriveRequest> findAll();
}