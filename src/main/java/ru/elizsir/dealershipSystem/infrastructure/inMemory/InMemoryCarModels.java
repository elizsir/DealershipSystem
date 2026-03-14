package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModelBuilder;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.CarModelsStorage;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryCarModels implements CarModelsStorage {
    private Map<UUID, CarModel> carModels;

    @Override
    public CarModel save(CarModel model) {
        if (model.getId() == null) {
            CarModel newCarModel = new CarModelBuilder()
                            .withModel(model.getModel())
                            .withBrand(model.getBrand())
                            .withPower(model.getPower())
                            .withBody(model.getBody())
                            .withCost(model.getBaseCost())
                            .withEngineCapacity(model.getEngineCapacity())
                            .withInterior(model.getInterior())
                            .withRudder(model.getRudder())
                            .withTransmission(model.getTransmission())
                            .withWheels(model.getWheels())
                            .withId(UUID.randomUUID())
                            .withCreatedAt(Instant.now())
                            .build();

            carModels.put(newCarModel.getId(), newCarModel);
            return newCarModel;
        } else{
            CarModel newCarModel = new CarModelBuilder()
                    .withModel(model.getModel())
                    .withBrand(model.getBrand())
                    .withPower(model.getPower())
                    .withBody(model.getBody())
                    .withCost(model.getBaseCost())
                    .withEngineCapacity(model.getEngineCapacity())
                    .withInterior(model.getInterior())
                    .withRudder(model.getRudder())
                    .withTransmission(model.getTransmission())
                    .withWheels(model.getWheels())
                    .withId(UUID.randomUUID())
                    .withCreatedAt(model.getCreatedAt())
                    .withUpdatedAt(Instant.now())
                    .withIsDeleted(model.isDeleted())
                    .build();

            carModels.put(model.getId(), newCarModel);
            return newCarModel;
        }
    }

    @Override
    public void deleteById(UUID carModelID) {
        for (CarModel model : carModels.values()){
            if (model.getId() == carModelID && !model.isDeleted()){
                model.setDeleted(true);
                return;
            }
        }
    }

    @Override
    public Optional<CarModel> findById(UUID carModelID) {
        for (CarModel model : carModels.values()){
            if (model.getId() == carModelID && !model.isDeleted()){
                return Optional.of(model);
            }
        }

        return Optional.empty();
    }

    @Override
    public List<CarModel> findAll() {
        return carModels.values().stream().filter(model -> !model.isDeleted()).toList();
    }
}