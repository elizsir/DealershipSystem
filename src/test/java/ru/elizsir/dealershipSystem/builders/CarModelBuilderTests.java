//package ru.elizsir.dealershipSystem.builders;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModel;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModelBuilder;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.Body;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.SparePartCategory;
//import ru.elizsir.dealershipSystem.orderService.domain.exceptions.DomainValidationException;
//import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;
//import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.EngineCapacity;
//import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Power;
//
//import java.util.HashSet;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class CarModelBuilderTests {
//
//    // Arrange
//    private UUID id;
//    private SparePart rudder;
//    private SparePart wheels;
//    private SparePart transmission;
//    private SparePart interior;
//
//    @BeforeEach
//    public void initialization(){
//        id = UUID.randomUUID();
//        rudder = new SparePart(new Cost(0.0), SparePartCategory.RUDDER, "simple", new HashSet<>());
//        wheels = new SparePart(new Cost(0.0), SparePartCategory.WHEELS, "17_STANDARD", new HashSet<>());
//        transmission = new SparePart(new Cost(0.0), SparePartCategory.TRANSMISSION, "mechanic_6", new HashSet<>());
//        interior = new SparePart(new Cost(0.0), SparePartCategory.INTERIOR, "leather", new HashSet<>());
//    }
//
//
//    @Test
//    public void shouldCreateCarModelSuccess(){
//
//        // Act
//        CarModel carModel = assertDoesNotThrow(() ->new CarModelBuilder()
//                .withBrand("BMW")
//                .withModel("320i")
//                .withBody(Body.SEDAN)
//                .withCost(new Cost(8000000.0))
//                .withEngineCapacity(new EngineCapacity(40))
//                .withPower(new Power(300))
//                .withInterior(interior)
//                .withRudder(rudder)
//                .withTransmission(transmission)
//                .withWheels(wheels)
//                .withId(id)
//                .build());
//
//        // Assert
//        assertEquals("BMW", carModel.getBrand());
//        assertEquals("320i", carModel.getModel());
//        assertEquals(Body.SEDAN, carModel.getBody());
//        assertEquals(8000000.0, carModel.getBaseCost().getCost());
//        assertEquals(40, carModel.getEngineCapacity().getEngineCapacity());
//        assertEquals(300, carModel.getPower().getPower());
//        assertEquals(interior, carModel.getInterior());
//        assertEquals(rudder, carModel.getRudder());
//        assertEquals(transmission, carModel.getTransmission());
//        assertEquals(wheels, carModel.getWheels());
//        assertEquals(id, carModel.getId());
//    }
//
//    @Test
//    public void shouldCreateCarModelWithoutAllParametersFailure(){
//
//        // Act
//        DomainValidationException carModel = assertThrows(DomainValidationException.class, () ->new CarModelBuilder()
//                .withBrand("BMW")
//                .withModel("320i")
//                .withBody(Body.SEDAN)
//                .withCost(new Cost(8000000.0))
//                .withEngineCapacity(new EngineCapacity(40))
//                .withInterior(interior)
//                .withRudder(rudder)
//                .withTransmission(transmission)
//                .withWheels(wheels)
//                .build());
//    }
//
//    @Test
//    public void shouldCreateCarModelFailure(){
//
//        // Act
//        DomainValidationException carModel = assertThrows(DomainValidationException.class, () ->new CarModelBuilder()
//                .withBrand("BMW")
//                .withModel("320i")
//                .withBody(Body.SEDAN)
//                .withCost(new Cost(8000000.0))
//                .withEngineCapacity(new EngineCapacity(40))
//                .withPower(new Power(300))
//                .withInterior(interior)
//                .withRudder(interior)
//                .withTransmission(transmission)
//                .withWheels(wheels)
//                .withId(id)
//                .build());
//    }
//}