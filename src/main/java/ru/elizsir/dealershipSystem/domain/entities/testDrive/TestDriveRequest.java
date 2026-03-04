package ru.elizsir.dealershipSystem.domain.entities.testDrive;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@Getter
public class TestDriveRequest {
    private final User client;
    private final Car car;
    private final LocalDateTime startTime;
    private final UUID id;
}