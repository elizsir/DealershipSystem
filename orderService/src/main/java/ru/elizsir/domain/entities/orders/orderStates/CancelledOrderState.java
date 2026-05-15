package ru.elizsir.domain.entities.orders.orderStates;

import java.util.Optional;

public class CancelledOrderState extends BaseOrderState {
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