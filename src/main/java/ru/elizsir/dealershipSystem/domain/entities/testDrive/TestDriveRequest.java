package ru.elizsir.dealershipSystem.domain.entities.testDrive;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.dealershipSystem.domain.entities.BaseEntity;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@SuperBuilder
@Entity
@NoArgsConstructor
@Table(name = "test_drive_requests")
public class TestDriveRequest extends BaseEntity {
    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @OneToOne
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
}