package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarBuilder;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.CarsStorage;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryCars implements CarsStorage {
    private Map<UUID, Car> cars;

    @Override
    public Car save(Car car) {
        if (car.getId() == null) {
            Car newCar = new CarBuilder()
                    .withCreatedAt(Instant.now())
                    .withId(UUID.randomUUID())
                    .withWheels(car.getWheels())
                    .withCarModel(car.getCarModel())
                    .withCarTarget(car.getTarget())
                    .withColor(car.getColor())
                    .withFuel(car.getFuel())
                    .withInterior(car.getInterior())
                    .withRudder(car.getRudder())
                    .withCreatedAt(Instant.now())
                    .withTransmission(car.getTransmission())
                    .withVehicleDrive(car.getVehicleDrive())
                    .build();

            cars.put(newCar.getId(), car);
            return newCar;
        } else{
            Car newCar = new CarBuilder()
                    .withCreatedAt(car.getCreatedAt())
                    .withUpdatedAt(Instant.now())
                    .withIsDeleted(car.isDeleted())
                    .withId(UUID.randomUUID())
                    .withWheels(car.getWheels())
                    .withCarModel(car.getCarModel())
                    .withCarTarget(car.getTarget())
                    .withColor(car.getColor())
                    .withFuel(car.getFuel())
                    .withInterior(car.getInterior())
                    .withRudder(car.getRudder())
                    .withCreatedAt(Instant.now())
                    .withTransmission(car.getTransmission())
                    .withVehicleDrive(car.getVehicleDrive())
                    .build();

            cars.put(newCar.getId(), car);
            return newCar;
        }
    }

    @Override
    public void deleteById(UUID id) {
        for (Car car : cars.values()){
            if (car.getId() == id && !car.isDeleted()){
                car.setDeleted(true);
                return;
            }
        }
    }

    @Override
    public Optional<Car> findById(UUID id) {
        for (Car car : cars.values()){
            if (car.getId() == id && !car.isDeleted()){
                return Optional.of(car);
            }
        }

        return Optional.empty();
    }

    @Override
    public List<Car> findAll() {
        return cars.values().stream().filter(car -> !car.isDeleted()).toList();
    }
}