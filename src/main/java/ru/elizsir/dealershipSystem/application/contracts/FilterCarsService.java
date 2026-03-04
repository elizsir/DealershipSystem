package ru.elizsir.dealershipSystem.application.contracts;

import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.enums.Body;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.Fuel;
import ru.elizsir.dealershipSystem.domain.enums.VehicleDrive;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.domain.valueObjects.Power;

import java.awt.*;
import java.util.List;

public interface FilterCarsService {

    List<Car> filterByTarget(List<Car> cars, List<CarTarget> targets);
    List<Car> filterByCost(List<Car> cars, Cost minCost, Cost maxCost);
    List<Car> filterByBrand(List<Car> cars, List<String> brands);
    List<Car> filterByModel(List<Car> cars, List<String> models);
    List<Car> filterByBody(List<Car> cars, List<Body> bodies);
    List<Car> filterByFuel(List<Car> cars,  List<Fuel> fuels);
    List<Car> filterByPower(List<Car> cars, Power minPower, Power maxPower);
    List<Car> filterByEngineCapacity(List<Car> cars, EngineCapacity minCapacity, EngineCapacity maxCapacity);
    List<Car> filterByTransmission(List<Car> cars, List<String> transmissions);
    List<Car> filterByVehicleDrive(List<Car> cars, List<VehicleDrive> vehicleDrives);
    List<Car> filterByColor(List<Car> cars, List<Color> colors);
}