package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarModelsStorage{
    CarModel save(CarModel model);
    void deleteById(UUID carModelID);
    Optional<CarModel> findById(UUID carModelID);
    List<CarModel> findAll();
}