package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.elizsir.domain.entities.testDrive.TestDriveRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TestDrivesStorage extends JpaRepository<TestDriveRequest, UUID> {
    Optional<TestDriveRequest> findByIdAndIsDeletedFalse(UUID id);
    List<TestDriveRequest> findAllByIsDeletedFalse();
}