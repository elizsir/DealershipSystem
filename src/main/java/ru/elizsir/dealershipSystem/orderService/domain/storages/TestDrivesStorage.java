package ru.elizsir.dealershipSystem.orderService.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.elizsir.dealershipSystem.orderService.domain.entities.testDrive.TestDriveRequest;

import java.util.UUID;

@Repository
public interface TestDrivesStorage extends JpaRepository<TestDriveRequest, UUID> { }