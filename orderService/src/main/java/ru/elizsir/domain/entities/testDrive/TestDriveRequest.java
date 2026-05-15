package ru.elizsir.domain.entities.testDrive;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.domain.entities.BaseEntity;
import ru.elizsir.domain.entities.testDrive.testDriveStates.BaseTestDriveState;
import ru.elizsir.infrastructure.database.converters.TestDriveStateConverter;

import java.time.LocalDateTime;
import java.util.Optional;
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

    @Convert(converter = TestDriveStateConverter.class)
    @Column(name = "test_drive_state", nullable = false)
    private BaseTestDriveState state;

    public void transitionTo(BaseTestDriveState newState) {
        state = newState;
    }

    public Optional<String> getCancellationReason(){
        return state.getCancellationReason();
    }
}