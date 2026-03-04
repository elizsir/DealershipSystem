package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.CarModelsStorage;

import java.util.List;
import java.util.UUID;

public class InMemoryCarModels implements CarModelsStorage {
    private List<CarModel> carModels;

    @Override
    public void add(CarModel model) {
        carModels.add(model);
    }

    @Override
    public void delete(UUID carModelID) {
        if (!carModels.removeIf(carModel -> carModel.getId() == carModelID)){
            throw new SearchException("This car model is not found");
        }
    }

    @Override
    public CarModel findById(UUID carModelID) {
        for (CarModel model : carModels){
            if (model.getId() == carModelID){
                return model;
            }
        }

        throw new SearchException("This car model is not found");
    }

    @Override
    public List<CarModel> findAll() {
        return carModels;
    }
}