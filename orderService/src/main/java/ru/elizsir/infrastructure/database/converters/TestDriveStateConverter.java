package ru.elizsir.infrastructure.database.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.elizsir.domain.entities.testDrive.testDriveStates.ApprovedTestDriveState;
import ru.elizsir.domain.entities.testDrive.testDriveStates.BaseTestDriveState;
import ru.elizsir.domain.entities.testDrive.testDriveStates.CancelledTestDriveState;
import ru.elizsir.domain.entities.testDrive.testDriveStates.CreatedTestDriveState;
import ru.elizsir.domain.exceptions.DomainValidationException;

@Converter
public class TestDriveStateConverter implements AttributeConverter<BaseTestDriveState, String> {
    public String convertToDatabaseColumn(BaseTestDriveState state){
        return state.getStateName();
    }

    public BaseTestDriveState convertToEntityAttribute(String state){
        switch (state.toLowerCase()){
            case "approved" : return new ApprovedTestDriveState();
            case "cancelled" : return new CancelledTestDriveState();
            case "created" : return new CreatedTestDriveState();
            default : throw new DomainValidationException("Incorrect order state");
        }
    }
}