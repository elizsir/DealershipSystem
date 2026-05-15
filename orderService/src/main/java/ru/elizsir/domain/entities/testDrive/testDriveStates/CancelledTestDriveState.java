package ru.elizsir.domain.entities.testDrive.testDriveStates;

import java.util.Optional;

public class CancelledTestDriveState extends BaseTestDriveState {
    private String cancellationReason;

    @Override
    public String getStateName() {
        return "cancelled";
    }

    @Override
    public Optional<String> getCancellationReason(){
        return Optional.of(cancellationReason);
    }

    public void setCancellationReason(String cancellationReason){
        this.cancellationReason = cancellationReason;
    }
}