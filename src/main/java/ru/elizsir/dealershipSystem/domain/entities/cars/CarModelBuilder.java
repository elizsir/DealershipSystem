package ru.elizsir.dealershipSystem.domain.entities.cars;

import ru.elizsir.dealershipSystem.domain.entities.spareParts.*;
import ru.elizsir.dealershipSystem.domain.enums.*;
import ru.elizsir.dealershipSystem.domain.exceptions.DomainValidationException;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.domain.valueObjects.Power;

import java.util.UUID;

public class CarModelBuilder{
    private Body body = null;
    private Power power = null;
    private EngineCapacity engineCapacity = null;
    private String brand = null;
    private String model = null;
    private SparePart wheels = null;
    private SparePart transmission = null;
    private SparePart rudder = null;
    private SparePart interior = null;
    private UUID id = null;
    private Cost baseCost = null;

    public CarModelBuilder withBody(Body newBody){
        body = newBody;
        return this;
    }

    public CarModelBuilder withId(UUID newId){
        id = newId;
        return this;
    }

    public CarModelBuilder withPower(Power newPower){
        power = newPower;
        return this;
    }

    public CarModelBuilder withEngineCapacity(EngineCapacity newEngineCapacity){
        engineCapacity = newEngineCapacity;
        return this;
    }

    public CarModelBuilder withBrand(String newBrand){
        brand = newBrand;
        return this;
    }

    public CarModelBuilder withModel(String newModel){
        model = newModel;
        return this;
    }

    public CarModelBuilder withInterior(SparePart newInterior){

        if (newInterior.getCategory() != SparePartCategory.INTERIOR){
            throw new DomainValidationException("This is not interior");
        }

        interior = newInterior;
        return this;
    }

    public CarModelBuilder withRudder(SparePart newRudder){

        if (newRudder.getCategory() != SparePartCategory.RUDDER){
            throw new DomainValidationException("This is not rudder");
        }

        rudder = newRudder;
        return this;
    }

    public CarModelBuilder withTransmission(SparePart newTransmission){

        if (newTransmission.getCategory() != SparePartCategory.TRANSMISSION){
            throw new DomainValidationException("This is not transmission");
        }

        transmission = newTransmission;
        return this;
    }

    public CarModelBuilder withWheels(SparePart newWheels){

        if (newWheels.getCategory() != SparePartCategory.WHEELS){
            throw new DomainValidationException("There are not wheels");
        }

        wheels = newWheels;
        return this;
    }

    public CarModelBuilder withCost(Cost newCost){
        baseCost = newCost;
        return this;
    }

    public CarModel build(){
        if (interior != null && rudder != null && transmission != null && wheels != null && baseCost != null && engineCapacity != null && power != null && body != null && brand != null && model != null && id != null) {
            return new CarModel(body, power, engineCapacity, brand, model, wheels, transmission, rudder, interior, id, baseCost);
        }

        throw new DomainValidationException("Not all necessary components for the carModel have been selected");
    }
}