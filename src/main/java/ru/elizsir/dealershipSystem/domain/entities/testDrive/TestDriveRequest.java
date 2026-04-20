package ru.elizsir.dealershipSystem.domain.entities.testDrive;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@Getter
@SuperBuilder
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "test_drive_requests")
public class TestDriveRequest extends BaseEntity {
    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @OneToOne
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
}