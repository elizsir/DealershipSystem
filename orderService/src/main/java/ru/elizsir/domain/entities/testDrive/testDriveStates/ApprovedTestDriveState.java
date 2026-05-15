package ru.elizsir.domain.entities.testDrive.testDriveStates;

import ru.elizsir.domain.entities.testDrive.TestDriveRequest;

public class ApprovedTestDriveState extends BaseTestDriveState {
    @Override
    public String getStateName() {
        return "approved";
    }

    @Override
    public void cancel(TestDriveRequest testDriveRequest, String cancellationReason) {
        CancelledTestDriveState state = new CancelledTestDriveState();
        state.setCancellationReason(cancellationReason);

        testDriveRequest.transitionTo(state);
    }
}