package ru.elizsir.dealershipSystem.orderService.domain.entities.testDrive;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.orderService.domain.entities.BaseEntity;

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

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
}