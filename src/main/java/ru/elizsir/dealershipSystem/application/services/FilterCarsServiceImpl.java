package ru.elizsir.dealershipSystem.application.services;

import lombok.AllArgsConstructor;
import ru.elizsir.dealershipSystem.application.contracts.FilterCarsService;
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

@AllArgsConstructor
public class FilterCarsServiceImpl implements FilterCarsService {

    @Override
    public List<Car> filterByTarget(List<Car> cars, List<CarTarget> targets){

        if (targets == null){
            return cars;
        }

        cars.removeIf(car -> !targets.contains(car.getTarget()));
        return cars;
    }

    @Override
    public List<Car> filterByCost(List<Car> cars, Cost minCost, Cost maxCost){
        cars.removeIf(car -> (car.getCost().getCost() > maxCost.getCost()) || (car.getCost().getCost() < minCost.getCost()));
        return cars;
    }

    @Override
    public List<Car> filterByBrand(List<Car> cars, List<String> brands){

        if (brands == null){
            return cars;
        }

        cars.removeIf(car -> !brands.contains(car.getCarModel().getBrand()));
        return cars;
    }

    @Override
    public List<Car> filterByModel(List<Car> cars, List<String> models){

        if (models == null){
            return cars;
        }

        cars.removeIf(car -> !models.contains(car.getCarModel().getModel()));
        return cars;
    }

    @Override
    public List<Car> filterByBody(List<Car> cars, List<Body> bodies){

        if (bodies == null){
            return cars;
        }

        cars.removeIf(car -> !bodies.contains(car.getCarModel().getBody()));
        return cars;
    }

    @Override
    public List<Car> filterByFuel(List<Car> cars,  List<Fuel> fuels){

        if (fuels == null){
            return cars;
        }

        cars.removeIf(car -> !fuels.contains(car.getFuel()));
        return cars;
    }

    @Override
    public List<Car> filterByPower(List<Car> cars, Power minPower, Power maxPower){
        cars.removeIf(car -> car.getCarModel().getPower().getPower() < minPower.getPower() || car.getCarModel().getPower().getPower() > maxPower.getPower());
        return cars;
    }

    @Override
    public List<Car> filterByEngineCapacity(List<Car> cars, EngineCapacity minCapacity, EngineCapacity maxCapacity){
        cars.removeIf(car -> car.getCarModel().getEngineCapacity().getEngineCapacity() > maxCapacity.getEngineCapacity() || car.getCarModel().getEngineCapacity().getEngineCapacity() < minCapacity.getEngineCapacity());
        return cars;
    }

    @Override
    public List<Car> filterByTransmission(List<Car> cars, List<String> transmissions){

        if (transmissions == null){
            return cars;
        }

        cars.removeIf(car -> {
            for (String transmission : transmissions) {
                if (car.getTransmission().getModel().contains(transmission)){
                    return false;
                }
            }

            return true;
        });

        return cars;
    }

    @Override
    public List<Car> filterByVehicleDrive(List<Car> cars, List<VehicleDrive> vehicleDrives){

        if (vehicleDrives == null){
            return cars;
        }

        cars.removeIf(car -> !vehicleDrives.contains(car.getVehicleDrive()));
        return cars;
    }

    @Override
    public List<Car> filterByColor(List<Car> cars, List<Color> colors){

        if (colors == null){
            return cars;
        }

        cars.removeIf(car -> !colors.contains(car.getColor()));
        return cars;
    }
}