package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;

import java.util.List;
import java.util.UUID;

public interface CarModelsStorage{
    void add(CarModel model);
    void delete(UUID carModelID);
    CarModel findById(UUID carModelID);
    List<CarModel> findAll();
}