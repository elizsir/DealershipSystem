package ru.elizsir.dealershipSystem.storageService.domain.entities.cars;

import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.storageService.domain.enums.Body;
import ru.elizsir.dealershipSystem.storageService.domain.enums.SparePartCategory;
import ru.elizsir.dealershipSystem.storageService.domain.exceptions.DomainValidationException;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Power;

import java.time.Instant;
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
    private Cost baseCost = null;
    private Instant createdAt = null;
    private Instant updatedAt = null;
    private boolean isDeleted = false;
    private UUID id = null;

    public CarModelBuilder withId(UUID newId){
        id = newId;
        return this;
    }

    public CarModelBuilder withCreatedAt(Instant time){
        createdAt = time;
        return this;
    }

    public CarModelBuilder withUpdatedAt(Instant time){
        updatedAt = time;
        return this;
    }

    public CarModelBuilder withIsDeleted(boolean deleted){
        isDeleted = deleted;
        return this;
    }


    public CarModelBuilder withBody(Body newBody){
        body = newBody;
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
        if (interior != null && rudder != null && transmission != null && wheels != null && baseCost != null && engineCapacity != null && power != null && body != null && brand != null && model != null) {

            return CarModel.builder()
                    .id(id)
                    .updatedAt(updatedAt)
                    .isDeleted(isDeleted)
                    .baseCost(baseCost)
                    .body(body)
                    .brand(brand)
                    .engineCapacity(engineCapacity)
                    .interior(interior)
                    .model(model)
                    .power(power)
                    .rudder(rudder)
                    .transmission(transmission)
                    .createdAt(createdAt)
                    .wheels(wheels)
                    .build();
        }

        throw new DomainValidationException("Not all necessary components for the carModel have been selected");
    }
}