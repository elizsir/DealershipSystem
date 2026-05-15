package ru.elizsir.domain.entities.testDrive.testDriveStates;

import ru.elizsir.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.domain.exceptions.DomainValidationException;

import java.util.Optional;

public abstract class BaseTestDriveState{
    public abstract String getStateName();

    public void approve(TestDriveRequest testDriveRequest){
        throw new DomainValidationException("Test drive request is not in the Created status");
    }

    public void cancel(TestDriveRequest testDriveRequest, String cancellationReason){
        throw new DomainValidationException("Test drive cannot be canceled");
    }

    public Optional<String> getCancellationReason(){
        return Optional.empty();
    }
}