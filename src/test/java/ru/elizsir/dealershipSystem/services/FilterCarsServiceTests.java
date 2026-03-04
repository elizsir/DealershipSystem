package ru.elizsir.dealershipSystem.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.elizsir.dealershipSystem.application.contracts.FilterCarsService;
import ru.elizsir.dealershipSystem.application.services.FilterCarsServiceImpl;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarBuilder;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModelBuilder;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.enums.*;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.domain.valueObjects.Power;

import java.awt.*;
import java.util.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FilterCarsServiceTests {
    private List<Car> cars = new ArrayList<Car>();
    private FilterCarsService filterCarsService = new FilterCarsServiceImpl();
    private Car car1;
    private Car car2;
    private Car car3;
    private Car car4;
    private Car car5;

    @BeforeEach
    public void initialization(){

        // Arrange
        SparePart rudder1 = new SparePart(new Cost(0.0), SparePartCategory.RUDDER, "simple", UUID.randomUUID(), new HashSet<>());
        SparePart wheels1 = new SparePart(new Cost(0.0), SparePartCategory.WHEELS, "17_STANDARD", UUID.randomUUID(), new HashSet<>());
        SparePart transmission1 = new SparePart(new Cost(0.0), SparePartCategory.TRANSMISSION, "mechanic_6", UUID.randomUUID(), new HashSet<>());
        SparePart interior1 = new SparePart(new Cost(0.0), SparePartCategory.INTERIOR, "leather", UUID.randomUUID(), new HashSet<>());

        CarModel carModel1 = new CarModelBuilder()
                .withBrand("BMW")
                .withModel("320i")
                .withBody(Body.SEDAN)
                .withCost(new Cost(8000000.0))
                .withEngineCapacity(new EngineCapacity(40))
                .withPower(new Power(300))
                .withInterior(interior1)
                .withRudder(rudder1)
                .withTransmission(transmission1)
                .withWheels(wheels1)
                .withId(UUID.randomUUID())
                .build();

        CarModel carModel2 = new CarModelBuilder()
                .withBrand("Lada")
                .withModel("Kalina")
                .withBody(Body.CONVERTIBLE)
                .withCost(new Cost(2000000.0))
                .withEngineCapacity(new EngineCapacity(20))
                .withPower(new Power(100))
                .withInterior(interior1)
                .withRudder(rudder1)
                .withTransmission(transmission1)
                .withWheels(wheels1)
                .withId(UUID.randomUUID())
                .build();

        CarModel carModel3 = new CarModelBuilder()
                .withBrand("Lada")
                .withModel("Vesta")
                .withBody(Body.SUV)
                .withCost(new Cost(2500000.0))
                .withEngineCapacity(new EngineCapacity(30))
                .withPower(new Power(200))
                .withInterior(interior1)
                .withRudder(rudder1)
                .withTransmission(transmission1)
                .withWheels(wheels1)
                .withId(UUID.randomUUID())
                .build();

        Set<CarModel> compatibleModels = new HashSet<CarModel>();
        compatibleModels.add(carModel1);

        SparePart rudder2 = new SparePart(new Cost(100000.0), SparePartCategory.RUDDER, "simple", UUID.randomUUID(), compatibleModels);
        SparePart wheels2 = new SparePart(new Cost(100000.0), SparePartCategory.WHEELS, "17_STANDARD", UUID.randomUUID(), compatibleModels);
        SparePart transmission2 = new SparePart(new Cost(100000.0), SparePartCategory.TRANSMISSION, "automatic_6", UUID.randomUUID(), compatibleModels);
        SparePart interior2 = new SparePart(new Cost(100000.0), SparePartCategory.INTERIOR, "leather", UUID.randomUUID(), compatibleModels);

        car1 = new CarBuilder()
                .withCarModel(carModel1)
                .withCarTarget(CarTarget.FREE)
                .withColor(new Color(10, 20, 30))
                .withFuel(Fuel.DIESEL)
                .withId(UUID.randomUUID())
                .withVehicleDrive(VehicleDrive.FULL)
                .build();
        car2 = new CarBuilder()
                .withCarModel(carModel1)
                .withCarTarget(CarTarget.PRODUCTION)
                .withColor(new Color(0, 255, 0))
                .withFuel(Fuel.DIESEL)
                .withId(UUID.randomUUID())
                .withVehicleDrive(VehicleDrive.BACK)
                .withWheels(wheels2)
                .build();
        car3 = new CarBuilder()
                .withCarModel(carModel1)
                .withCarTarget(CarTarget.TEST_DRIVE)
                .withColor(new Color(200, 200, 200))
                .withFuel(Fuel.DIESEL)
                .withId(UUID.randomUUID())
                .withVehicleDrive(VehicleDrive.FRONT)
                .withWheels(wheels2)
                .withTransmission(transmission2)
                .withRudder(rudder2)
                .withInterior(interior2)
                .build();
        car4 = new CarBuilder()
                .withCarModel(carModel2)
                .withCarTarget(CarTarget.TEST_DRIVE)
                .withColor(new Color(255, 0, 100))
                .withFuel(Fuel.ELECTRICITY)
                .withId(UUID.randomUUID())
                .withVehicleDrive(VehicleDrive.FRONT)
                .build();

        car5 = new CarBuilder()
                .withCarModel(carModel3)
                .withCarTarget(CarTarget.TEST_DRIVE)
                .withColor(new Color(200, 100, 100))
                .withFuel(Fuel.ELECTRICITY)
                .withId(UUID.randomUUID())
                .withVehicleDrive(VehicleDrive.FRONT)
                .build();

        cars.add(car1);
        cars.add(car2);
        cars.add(car3);
        cars.add(car4);
        cars.add(car5);
    }

    @Test
    public void shouldFilterByTargetSuccess(){
        // Arrange
        List<CarTarget> targets = new ArrayList<CarTarget>();
        targets.add(CarTarget.PRODUCTION);
        targets.add(CarTarget.FREE);
        List<Car> expectedCars = new ArrayList<>();
        expectedCars.add(car1);
        expectedCars.add(car2);

        // Act
        List<Car> result = filterCarsService.filterByTarget(cars, targets);

        // Assert
        assertEquals(result, expectedCars);
    }

    @Test
    public void shouldFilterByTargetWithoutParametersSuccess(){
        // Arrange
        List<CarTarget> targets = null;

        // Act
        List<Car> result = filterCarsService.filterByTarget(cars, targets);

        // Assert
        assertEquals(result, cars);
    }

    @Test
    public void shouldFilterByCostSuccess(){
        // Arrange
        Cost minCost = new Cost(8000001.0);
        Cost maxCost = new Cost(8300000.0);
        List<Car> expectedCars = new LinkedList<>();
        expectedCars.add(car2);

        // Act
        List<Car> result = filterCarsService.filterByCost(cars, minCost, maxCost);

        // Assert
        assertEquals(expectedCars, result);
    }

    @Test
    public void shouldFilterByBrandSuccess(){
        // Arrange
        List<String> brands = new ArrayList<>();
        brands.add("BMW");
        List<Car> expectedCars = new ArrayList<>();
        expectedCars.add(car1);
        expectedCars.add(car2);
        expectedCars.add(car3);

        // Act
        List<Car> result = filterCarsService.filterByBrand(cars, brands);

        // Assert
        assertEquals(expectedCars, result);
    }

    @Test
    public void shouldFilterByBrandWithoutParametersSuccess(){
        // Arrange
        List<String> brands = null;

        // Act
        List<Car> result = filterCarsService.filterByBrand(cars, brands);

        // Assert
        assertEquals(result, cars);
    }

    @Test
    public void shouldFilterByModelSuccess(){
        // Arrange
        List<String> models = new ArrayList<>();
        models.add("Kalina");
        List<Car> expectedCars = new ArrayList<>();
        expectedCars.add(car4);

        // Act
        List<Car> result = filterCarsService.filterByModel(cars, models);

        // Assert
        assertEquals(expectedCars, result);
    }

    @Test
    public void shouldFilterByModelWithoutParametersSuccess(){
        // Arrange
        List<String> models = null;

        // Act
        List<Car> result = filterCarsService.filterByModel(cars, models);

        // Assert
        assertEquals(result, cars);
    }

    @Test
    public void shouldFilterByBodySuccess(){
        // Arrange
        List<Body> bodies = new ArrayList<>();
        bodies.add(Body.SEDAN);
        bodies.add(Body.SUV);
        List<Car> expectedCars = new ArrayList<>();
        expectedCars.add(car1);
        expectedCars.add(car2);
        expectedCars.add(car3);
        expectedCars.add(car5);

        // Act
        List<Car> result = filterCarsService.filterByBody(cars, bodies);

        // Assert
        assertEquals(expectedCars, result);
    }

    @Test
    public void shouldFilterByBodyWithoutParametersSuccess(){
        // Arrange
        List<Body> bodies = null;

        // Act
        List<Car> result = filterCarsService.filterByBody(cars, bodies);

        // Assert
        assertEquals(result, cars);
    }

    @Test
    public void shouldFilterByFuelSuccess(){
        // Arrange
        List<Fuel> fuels = new ArrayList<>();
        fuels.add(Fuel.ELECTRICITY);

        List<Car> expectedCars = new ArrayList<>();
        expectedCars.add(car4);
        expectedCars.add(car5);

        // Act
        List<Car> result = filterCarsService.filterByFuel(cars, fuels);

        // Assert
        assertEquals(expectedCars, result);
    }

    @Test
    public void shouldFilterByFuelWithoutParametersSuccess(){
        // Arrange
        List<Fuel> fuels = null;

        // Act
        List<Car> result = filterCarsService.filterByFuel(cars, fuels);

        // Assert
        assertEquals(result, cars);
    }

    @Test
    public void shouldFilterByPowerSuccess(){
        // Arrange
        Power minPower = new Power(101);
        Power maxPower = new Power(201);
        List<Car> expectedCars = new LinkedList<>();
        expectedCars.add(car5);

        // Act
        List<Car> result = filterCarsService.filterByPower(cars, minPower, maxPower);

        // Assert
        assertEquals(expectedCars, result);
    }

    @Test
    public void shouldFilterByEngineCapacitySuccess(){
        // Arrange
        EngineCapacity minEngineCapacity = new EngineCapacity(28);
        EngineCapacity maxEngineCapacity = new EngineCapacity(32);
        List<Car> expectedCars = new LinkedList<>();
        expectedCars.add(car5);

        // Act
        List<Car> result = filterCarsService.filterByEngineCapacity(cars, minEngineCapacity, maxEngineCapacity);

        // Assert
        assertEquals(expectedCars, result);
    }

    @Test
    public void shouldFilterByTransmissionSuccess(){
        // Arrange
        List<String> transmissions = new ArrayList<>();
        transmissions.add("mechanic");

        List<Car> expectedCars = new ArrayList<>();
        expectedCars.add(car1);
        expectedCars.add(car2);
        expectedCars.add(car4);
        expectedCars.add(car5);

        // Act
        List<Car> result = filterCarsService.filterByTransmission(cars, transmissions);

        // Assert
        assertEquals(expectedCars, result);
    }

    @Test
    public void shouldFilterByTransmissionWithoutParametersSuccess(){
        // Arrange
        List<String> transmissions = null;

        // Act
        List<Car> result = filterCarsService.filterByTransmission(cars, transmissions);

        // Assert
        assertEquals(result, cars);
    }

    @Test
    public void shouldFilterByVehicleDriveSuccess(){
        // Arrange
        List<VehicleDrive> vehicleDrives = new ArrayList<>();
        vehicleDrives.add(VehicleDrive.BACK);
        vehicleDrives.add(VehicleDrive.FULL);

        List<Car> expectedCars = new ArrayList<>();
        expectedCars.add(car1);
        expectedCars.add(car2);

        // Act
        List<Car> result = filterCarsService.filterByVehicleDrive(cars, vehicleDrives);

        // Assert
        assertEquals(expectedCars, result);
    }

    @Test
    public void shouldFilterByVehicleDriveWithoutParametersSuccess(){
        // Arrange
        List<VehicleDrive> vehicleDrives = null;

        // Act
        List<Car> result = filterCarsService.filterByVehicleDrive(cars, vehicleDrives);

        // Assert
        assertEquals(result, cars);
    }

    @Test
    public void shouldFilterByColorSuccess(){
        // Arrange
        List<Color> colors = new ArrayList<>();
        colors.add(new Color(10, 20, 30));
        colors.add(new Color(0, 255, 0));

        List<Car> expectedCars = new ArrayList<>();
        expectedCars.add(car1);
        expectedCars.add(car2);

        // Act
        List<Car> result = filterCarsService.filterByColor(cars, colors);

        // Assert
        assertEquals(expectedCars, result);
    }

    @Test
    public void shouldFilterByColorWithoutParametersSuccess(){
        // Arrange
        List<Color> colors = null;

        // Act
        List<Car> result = filterCarsService.filterByColor(cars, colors);

        // Assert
        assertEquals(result, cars);
    }
}