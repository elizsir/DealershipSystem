package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.CarsStorage;

import java.util.List;
import java.util.UUID;

public class InMemoryCars implements CarsStorage {
    private List<Car> cars;

    @Override
    public void add(Car car) {
        cars.add(car);
    }

    @Override
    public void delete(UUID id) {
        if (!cars.removeIf(car -> car.getId() == id)){
            throw new SearchException("This car is not found");
        }
    }

    @Override
    public Car findById(UUID id) {
        for (Car car : cars){
            if (car.getId() == id){
                return car;
            }
        }

        throw new SearchException("This car is not found");
    }

    @Override
    public List<Car> findAll() {
        return cars;
    }
}