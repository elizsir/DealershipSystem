package ru.elizsir.dealershipSystem.domain.entities.cars;

import ru.elizsir.dealershipSystem.domain.entities.spareParts.*;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.Fuel;
import ru.elizsir.dealershipSystem.domain.enums.SparePartCategory;
import ru.elizsir.dealershipSystem.domain.enums.VehicleDrive;
import ru.elizsir.dealershipSystem.domain.exceptions.DomainValidationException;
import ru.elizsir.dealershipSystem.domain.exceptions.IncompatibleComponentException;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;

import java.awt.*;
import java.util.UUID;

public class CarBuilder{
    private SparePart interior = null;
    private SparePart rudder = null;
    private SparePart transmission = null;
    private SparePart wheels = null;
    private Cost cost = new Cost(0.0);
    private Fuel fuel = null;
    private VehicleDrive vehicleDrive = null;
    private Color color = null;
    private CarModel carModel = null;
    private UUID id = null;
    private CarTarget target = null;

    public CarBuilder withCarTarget(CarTarget newTarget){
        target = newTarget;
        return this;
    }

    public CarBuilder withId(UUID newId){
        id = newId;
        return this;
    }

    public CarBuilder withFuel(Fuel newFuel){
        fuel = newFuel;
        return this;
    }

    public CarBuilder withVehicleDrive(VehicleDrive newVehicleDrive){
        vehicleDrive = newVehicleDrive;
        return this;
    }

    public CarBuilder withColor(Color newColor){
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

    public CarBuilder withInterior(SparePart newInterior){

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

    public CarBuilder withRudder(SparePart newRudder){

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

    public CarBuilder withTransmission(SparePart newTransmission){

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

    public CarBuilder withWheels(SparePart newWheels){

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
        if (interior != null && rudder != null && transmission != null && wheels != null && fuel != null && vehicleDrive != null && color != null && carModel != null && target != null) {
            return new Car(carModel, fuel, vehicleDrive, id, target, cost, color, wheels, transmission, rudder, interior);
        }

        throw new DomainValidationException("Not all necessary components for the car have been selected");
    }
}