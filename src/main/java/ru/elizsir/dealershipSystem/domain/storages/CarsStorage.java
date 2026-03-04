package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.entities.cars.Car;

import java.util.List;
import java.util.UUID;

public interface CarsStorage {
    void add(Car car);
    void delete(UUID id);
    Car findById(UUID id);
    List<Car> findAll();
}