//package ru.elizsir.dealershipSystem.builders;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.Car;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarBuilder;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModel;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModelBuilder;
//import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;
//import ru.elizsir.dealershipSystem.orderService.domain.exceptions.DomainValidationException;
//import ru.elizsir.dealershipSystem.orderService.domain.exceptions.IncompatibleComponentException;
//import ru.elizsir.dealershipSystem.storageService.domain.enums.*;
//import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;
//import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.EngineCapacity;
//import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Power;
//
//import java.util.HashSet;
//import java.util.Set;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class CarBuilderTests {
//
//    // Arrange
//    private UUID id;
//    private SparePart rudder;
//    private SparePart wheels;
//    private SparePart transmission;
//    private SparePart interior;
//    private CarModel carModel;
//
//    private Set<CarModel> compatibleModels = new HashSet<CarModel>();
//
//    private SparePart newRudder;
//    private SparePart newWheels;
//    private SparePart newTransmission;
//    private SparePart newInterior;
//
//    @BeforeEach
//    public void initialization(){
//        id = UUID.randomUUID();
//        rudder = new SparePart(new Cost(0.0), SparePartCategory.RUDDER, "simple", new HashSet<>());
//        wheels = new SparePart(new Cost(0.0), SparePartCategory.WHEELS, "17_STANDARD", new HashSet<>());
//        transmission = new SparePart(new Cost(0.0), SparePartCategory.TRANSMISSION, "mechanic_6", new HashSet<>());
//        interior = new SparePart(new Cost(0.0), SparePartCategory.INTERIOR, "leather", new HashSet<>());
//
//        carModel = new CarModelBuilder()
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
//                .withId(UUID.randomUUID())
//                .build();
//
//        compatibleModels.add(carModel);
//
//        newRudder = new SparePart(new Cost(100000.0), SparePartCategory.RUDDER, "simple", compatibleModels);
//        newWheels = new SparePart(new Cost(100000.0), SparePartCategory.WHEELS, "17_STANDARD", compatibleModels);
//        newTransmission = new SparePart(new Cost(100000.0), SparePartCategory.TRANSMISSION, "mechanic_6", compatibleModels);
//        newInterior = new SparePart(new Cost(100000.0), SparePartCategory.INTERIOR, "leather", compatibleModels);
//    }
//
//    @Test
//    public void shouldCreateCarWithoutParametersSuccess(){
//
//        // Act
//        Car car = assertDoesNotThrow(() ->new CarBuilder()
//                .withCarModel(carModel)
//                .withCarTarget(CarTarget.STOCK)
//                .withColor(CarColor.BLUE)
//                .withFuel(Fuel.DIESEL)
//                .withId(id)
//                .withVehicleDrive(VehicleDrive.BACK)
//                .build());
//
//        // Assert
//        assertEquals(carModel, car.getCarModel());
//        assertEquals(CarTarget.STOCK, car.getTarget());
//        assertEquals(CarColor.BLUE, car.getColor());
//        assertEquals(Fuel.DIESEL, car.getFuel());
//        assertEquals(id, car.getId());
//        assertEquals(VehicleDrive.BACK, car.getVehicleDrive());
//        assertEquals(carModel.getInterior(), car.getInterior());
//        assertEquals(carModel.getRudder(), car.getRudder());
//        assertEquals(carModel.getTransmission(), car.getTransmission());
//        assertEquals(carModel.getWheels(), car.getWheels());
//        assertEquals(carModel.getBaseCost(), car.getCost());
//
//    }
//
//    @Test
//    public void shouldCreateCarWithoutParametersFailure(){
//
//        // Act
//        DomainValidationException car = assertThrows(DomainValidationException.class, () ->new CarBuilder()
//                .withCarModel(carModel)
//                .withCarTarget(CarTarget.STOCK)
//                .withColor(CarColor.BLUE)
//                .withFuel(Fuel.DIESEL)
//                .withId(id)
//                .build());
//    }
//
//    @Test
//    public void shouldCreateCarWithIncorrectParametersFailure(){
//
//        // Act
//        DomainValidationException car = assertThrows(DomainValidationException.class, () ->new CarBuilder()
//                .withCarModel(carModel)
//                .withCarTarget(CarTarget.STOCK)
//                .withColor(CarColor.BLUE)
//                .withFuel(Fuel.DIESEL)
//                .withId(id)
//                .withVehicleDrive(VehicleDrive.BACK)
//                .withInterior(newInterior)
//                .withRudder(newRudder)
//                .withTransmission(newTransmission)
//                .withWheels(newTransmission)
//                .build());
//    }
//
//    @Test
//    public void shouldCreateCarWithIncompatibleParametersFailure(){
//
//        // Act
//        IncompatibleComponentException car = assertThrows(IncompatibleComponentException.class, () ->new CarBuilder()
//                .withCarModel(carModel)
//                .withCarTarget(CarTarget.STOCK)
//                .withColor(CarColor.BLUE)
//                .withFuel(Fuel.DIESEL)
//                .withId(id)
//                .withVehicleDrive(VehicleDrive.BACK)
//                .withInterior(interior)
//                .withRudder(rudder)
//                .withTransmission(transmission)
//                .withWheels(transmission)
//                .build());
//    }
//
//    @Test
//    public void shouldCreateCarWithoutModelFailure(){
//
//        // Act
//        DomainValidationException car = assertThrows(DomainValidationException.class, () ->new CarBuilder()
//                .withCarTarget(CarTarget.STOCK)
//                .withColor(CarColor.BLUE)
//                .withFuel(Fuel.DIESEL)
//                .withId(id)
//                .withVehicleDrive(VehicleDrive.BACK)
//                .withInterior(newInterior)
//                .withRudder(newRudder)
//                .withTransmission(newTransmission)
//                .withWheels(newTransmission)
//                .withCarModel(carModel)
//                .build());
//    }
//
//    @Test
//    public void shouldCreateCarWithCompatibleParametersSuccess(){
//
//        // Act
//        Car car = assertDoesNotThrow(() ->new CarBuilder()
//                .withCarModel(carModel)
//                .withCarTarget(CarTarget.STOCK)
//                .withColor(CarColor.BLUE)
//                .withFuel(Fuel.DIESEL)
//                .withId(id)
//                .withVehicleDrive(VehicleDrive.BACK)
//                .withInterior(newInterior)
//                .withRudder(newRudder)
//                .withTransmission(newTransmission)
//                .withWheels(newWheels)
//                .build());
//
//        // Assert
//        assertEquals(carModel, car.getCarModel());
//        assertEquals(CarTarget.STOCK, car.getTarget());
//        assertEquals(CarColor.BLUE, car.getColor());
//        assertEquals(Fuel.DIESEL, car.getFuel());
//        assertEquals(id, car.getId());
//        assertEquals(VehicleDrive.BACK, car.getVehicleDrive());
//        assertEquals(newInterior, car.getInterior());
//        assertEquals(newRudder, car.getRudder());
//        assertEquals(newTransmission, car.getTransmission());
//        assertEquals(newWheels, car.getWheels());
//        assertEquals(carModel.getBaseCost().getCost() + newRudder.getCost().getCost() + newWheels.getCost().getCost() + newInterior.getCost().getCost() + newTransmission.getCost().getCost(), car.getCost().getCost());
//    }
//}