package ru.elizsir.domain.entities.testDrive.testDriveStates;

import ru.elizsir.domain.entities.testDrive.TestDriveRequest;

public class CreatedTestDriveState extends BaseTestDriveState {

    @Override
    public String getStateName() {
        return "created";
    }

    public void approve(TestDriveRequest testDriveRequest){
        testDriveRequest.transitionTo(new ApprovedTestDriveState());
    }

    @Override
    public void cancel(TestDriveRequest testDriveRequest, String cancellationReason) {
        CancelledTestDriveState state = new CancelledTestDriveState();
        state.setCancellationReason(cancellationReason);

        testDriveRequest.transitionTo(state);
    }
}