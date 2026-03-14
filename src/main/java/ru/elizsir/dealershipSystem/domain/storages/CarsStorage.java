package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.entities.cars.Car;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarsStorage{
    Car save(Car car);
    void deleteById(UUID id);
    Optional<Car> findById(UUID id);
    List<Car> findAll();
}