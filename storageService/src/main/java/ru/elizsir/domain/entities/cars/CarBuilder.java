package ru.elizsir.domain.entities.cars;

import org.springframework.stereotype.Component;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;
import ru.elizsir.domain.enums.CarColor;
import ru.elizsir.domain.enums.CarTarget;
import ru.elizsir.domain.enums.SparePartCategory;
import ru.elizsir.domain.exceptions.DomainValidationException;
import ru.elizsir.domain.exceptions.IncompatibleComponentException;
import ru.elizsir.domain.valueObjects.Cost;

import java.time.Instant;
import java.util.UUID;

public class CarBuilder{
    private SparePartInfo interior = null;
    private SparePartInfo rudder = null;
    private SparePartInfo transmission = null;
    private SparePartInfo wheels = null;
    private Cost cost = new Cost(0.0);
    private CarColor color = null;
    private CarModel carModel = null;
    private UUID id = null;
    private CarTarget target = null;
    private Instant createdAt = null;
    private Instant updatedAt = null;
    private boolean isDeleted = false;

    public CarBuilder withCreatedAt(Instant time){
        createdAt = time;
        return this;
    }

    public CarBuilder withUpdatedAt(Instant time){
        updatedAt = time;
        return this;
    }

    public CarBuilder withIsDeleted(boolean deleted){
        isDeleted = deleted;
        return this;
    }

    public CarBuilder withCarTarget(CarTarget newTarget){
        target = newTarget;
        return this;
    }

    public CarBuilder withId(UUID newId){
        id = newId;
        return this;
    }

    public CarBuilder withColor(CarColor newColor){
        color = newColor;
        return this;
    }

    public CarBuilder withCarModel(CarModel newCarModel){
        carModel = newCarModel;
        transmission = newCarModel.getTransmission();
        rudder = newCarModel.getRudder();
        wheels = newCarModel.getWheels();
        interior = newCarModel.getInterior();
        cost = newCarModel.getBaseCost();
        return this;
    }

    public CarBuilder withInterior(SparePartInfo newInterior){

        if (newInterior == null){
            return this;
        }

        if (carModel == null){
            throw new DomainValidationException("The car model is not selected");
        }

        if (newInterior.getCategory() != SparePartCategory.INTERIOR){
            throw new DomainValidationException("This is not interior");
        }

        if (newInterior.isCompatible(carModel)){
            interior = newInterior;
            cost = new Cost(cost.getCost() + newInterior.getCost().getCost());
            return this;
        }

        throw new IncompatibleComponentException("Car is not compatible with this interior");
    }

    public CarBuilder withRudder(SparePartInfo newRudder){

        if (newRudder == null){
            return this;
        }

        if (carModel == null){
            throw new DomainValidationException("The car model is not selected");
        }

        if (newRudder.getCategory() != SparePartCategory.RUDDER){
            throw new DomainValidationException("This is not rudder");
        }

        if (newRudder.isCompatible(carModel)){
            rudder = newRudder;
            cost = new Cost(cost.getCost() + newRudder.getCost().getCost());
            return this;
        }

        throw new IncompatibleComponentException("Car is not compatible with this rudder");
    }

    public CarBuilder withTransmission(SparePartInfo newTransmission){

        if (newTransmission == null){
            return this;
        }

        if (carModel == null){
            throw new DomainValidationException("The car model is not selected");
        }

        if (newTransmission.getCategory() != SparePartCategory.TRANSMISSION){
            throw new DomainValidationException("This is not transmission");
        }

        if (newTransmission.isCompatible(carModel)){
            transmission = newTransmission;
            cost = new Cost(cost.getCost() + newTransmission.getCost().getCost());

            return this;
        }

        throw new IncompatibleComponentException("Car is not compatible with this transmission");
    }

    public CarBuilder withWheels(SparePartInfo newWheels){

        if (newWheels == null){
            return this;
        }

        if (carModel == null){
            throw new DomainValidationException("The car model is not selected");
        }

        if (newWheels.getCategory() != SparePartCategory.WHEELS){
            throw new DomainValidationException("There are not wheels");
        }

        if (newWheels.isCompatible(carModel)){
            wheels = newWheels;
            cost = new Cost(cost.getCost() + newWheels.getCost().getCost());
            return this;
        }

        throw new IncompatibleComponentException("Car is not compatible with this wheels");
    }

    public Car build(){
        if (interior != null && rudder != null && transmission != null && wheels != null && color != null && carModel != null && target != null) {
            return Car.builder()
                    .isDeleted(isDeleted)
                    .id(id)
                    .createdAt(createdAt)
                    .carModel(carModel)
                    .color(color)
                    .cost(cost)
                    .interior(interior)
                    .rudder(rudder)
                    .target(target)
                    .transmission(transmission)
                    .updatedAt(updatedAt)
                    .wheels(wheels)
                    .build();
        }
        throw new DomainValidationException("Not all necessary components for the car have been selected");
    }
}