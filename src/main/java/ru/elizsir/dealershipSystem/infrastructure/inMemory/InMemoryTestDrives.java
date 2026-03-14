package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.TestDrivesStorage;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryTestDrives implements TestDrivesStorage {
    private Map<UUID, TestDriveRequest> testDrives;

    /*@Override*/
    public TestDriveRequest save(TestDriveRequest request) {
        if (request.getId() == null){
            TestDriveRequest newRequest = TestDriveRequest.builder()
                    .car(request.getCar())
                    .id(UUID.randomUUID())
                    .client(request.getClient())
                    .createdAt(Instant.now())
                    .startTime(request.getStartTime())
                    .build();

            testDrives.put(newRequest.getId(), newRequest);
            return newRequest;
        } else{
            TestDriveRequest newRequest = TestDriveRequest.builder()
                    .car(request.getCar())
                    .id(UUID.randomUUID())
                    .client(request.getClient())
                    .createdAt(request.getCreatedAt())
                    .updatedAt(Instant.now())
                    .isDeleted(request.isDeleted())
                    .startTime(request.getStartTime())
                    .build();

            testDrives.put(newRequest.getId(), newRequest);
            return newRequest;
        }
    }

    @Override
    public void deleteById(UUID id) {
        for (TestDriveRequest request : testDrives.values()){
            if (request.getId() == id && !request.isDeleted()){
                request.setDeleted(true);
                return;
            }
        }
    }

    @Override
    public Optional<TestDriveRequest> findById(UUID id) {
        for (TestDriveRequest request : testDrives.values()){
            if (request.getId() == id && !request.isDeleted()){
                return Optional.of(request);
            }
        }

        return Optional.empty();
    }

    @Override
    public List<TestDriveRequest> findAll() {
        return testDrives.values().stream().filter(request -> !request.isDeleted()).toList();
    }
}