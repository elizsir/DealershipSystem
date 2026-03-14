package ru.elizsir.dealershipSystem.domain.entities.testDrive;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@Getter
@SuperBuilder
public class TestDriveRequest extends BaseEntity {
    private final User client;
    private final Car car;
    private final LocalDateTime startTime;
}