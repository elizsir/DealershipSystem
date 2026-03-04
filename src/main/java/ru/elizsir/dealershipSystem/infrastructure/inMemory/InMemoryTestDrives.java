package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.TestDrivesStorage;

import java.util.List;
import java.util.UUID;

public class InMemoryTestDrives implements TestDrivesStorage {
    private List<TestDriveRequest> testDrives;

    @Override
    public void add(TestDriveRequest request) {
        testDrives.add(request);
    }

    @Override
    public void delete(UUID id) {
        if (!testDrives.removeIf(testDriveRequest -> testDriveRequest.getId() == id)){
            throw new SearchException("This test drive request is not found");
        }
    }

    @Override
    public TestDriveRequest findById(UUID id) {
        for (TestDriveRequest request : testDrives){
            if (request.getId() == id){
                return request;
            }
        }

        throw new SearchException("This test drive request is not found");
    }

    @Override
    public List<TestDriveRequest> findAll() {
        return testDrives;
    }
}