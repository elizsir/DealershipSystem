package ru.elizsir.builders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.elizsir.domain.entities.cars.CarModel;
import ru.elizsir.domain.entities.cars.CarModelBuilder;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;
import ru.elizsir.domain.enums.Body;
import ru.elizsir.domain.enums.Fuel;
import ru.elizsir.domain.enums.SparePartCategory;
import ru.elizsir.domain.enums.VehicleDrive;
import ru.elizsir.domain.exceptions.DomainValidationException;
import ru.elizsir.domain.valueObjects.Cost;
import ru.elizsir.domain.valueObjects.EngineCapacity;
import ru.elizsir.domain.valueObjects.Power;

import java.util.HashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CarModelBuilderTests {

    // Arrange
    private UUID id;
    private SparePartInfo rudder;
    private SparePartInfo wheels;
    private SparePartInfo transmission;
    private SparePartInfo interior;

    @BeforeEach
    public void initialization(){
        id = UUID.randomUUID();
        rudder = new SparePartInfo(new Cost(0.0), SparePartCategory.RUDDER, "simple", new HashSet<>());
        wheels = new SparePartInfo(new Cost(0.0), SparePartCategory.WHEELS, "17_STANDARD", new HashSet<>());
        transmission = new SparePartInfo(new Cost(0.0), SparePartCategory.TRANSMISSION, "mechanic_6", new HashSet<>());
        interior = new SparePartInfo(new Cost(0.0), SparePartCategory.INTERIOR, "leather", new HashSet<>());
    }


    @Test
    public void shouldCreateCarModelSuccess(){

        // Act
        CarModel carModel = assertDoesNotThrow(() ->new CarModelBuilder()
                .withBrand("BMW")
                .withModel("320i")
                .withBody(Body.SEDAN)
                .withCost(new Cost(8000000.0))
                .withEngineCapacity(new EngineCapacity(40))
                .withPower(new Power(300))
                .withInterior(interior)
                .withRudder(rudder)
                .withTransmission(transmission)
                .withWheels(wheels)
                .withId(id)
                .withFuel(Fuel.DIESEL)
                .withVehicleDrive(VehicleDrive.BACK)
                .build());

        // Assert
        assertEquals("BMW", carModel.getBrand());
        assertEquals("320i", carModel.getModel());
        assertEquals(Body.SEDAN, carModel.getBody());
        assertEquals(8000000.0, carModel.getBaseCost().getCost());
        assertEquals(40, carModel.getEngineCapacity().getEngineCapacity());
        assertEquals(300, carModel.getPower().getPower());
        assertEquals(interior, carModel.getInterior());
        assertEquals(rudder, carModel.getRudder());
        assertEquals(transmission, carModel.getTransmission());
        assertEquals(wheels, carModel.getWheels());
        assertEquals(id, carModel.getId());
        assertEquals(carModel.getFuel(), Fuel.DIESEL);
        assertEquals(carModel.getVehicleDrive(), VehicleDrive.BACK);
    }

    @Test
    public void shouldCreateCarModelWithoutAllParametersFailure(){

        // Act
        DomainValidationException carModel = assertThrows(DomainValidationException.class, () ->new CarModelBuilder()
                .withBrand("BMW")
                .withModel("320i")
                .withBody(Body.SEDAN)
                .withCost(new Cost(8000000.0))
                .withEngineCapacity(new EngineCapacity(40))
                .withInterior(interior)
                .withRudder(rudder)
                .withTransmission(transmission)
                .withWheels(wheels)
                .build());
    }

    @Test
    public void shouldCreateCarModelFailure(){

        // Act
        DomainValidationException carModel = assertThrows(DomainValidationException.class, () ->new CarModelBuilder()
                .withBrand("BMW")
                .withModel("320i")
                .withBody(Body.SEDAN)
                .withCost(new Cost(8000000.0))
                .withEngineCapacity(new EngineCapacity(40))
                .withPower(new Power(300))
                .withInterior(interior)
                .withRudder(interior)
                .withTransmission(transmission)
                .withWheels(wheels)
                .withId(id)
                .withFuel(Fuel.DIESEL)
                .withVehicleDrive(VehicleDrive.BACK)
                .build());
    }
}