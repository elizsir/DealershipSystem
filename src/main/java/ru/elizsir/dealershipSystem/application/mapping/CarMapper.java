package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.application.dto.CarDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarBuilder;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.enums.CarColor;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.Fuel;
import ru.elizsir.dealershipSystem.domain.enums.VehicleDrive;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;

import java.awt.*;
import java.time.Instant;
import java.util.UUID;

@AllArgsConstructor
public class CarMapper {
    private final ModelMapper modelMapper;

    public Car toModel(CarDTO carDTO, CarModel carModel, SparePart wheels, SparePart transmission, SparePart interior, SparePart rudder){
        Fuel fuel = modelMapper.map(carDTO.getFuel(), Fuel.class);
        VehicleDrive vehicleDrive = modelMapper.map(carDTO.getVehicleDrive(), VehicleDrive.class);
        CarTarget carTarget = modelMapper.map(carDTO.getTarget(), CarTarget.class);
        CarColor color = modelMapper.map(carDTO.getColor(), CarColor.class);
        Instant createdAt = modelMapper.map(carDTO.getCreatedAt(), Instant.class);
        Instant updatedAt = modelMapper.map(carDTO.getUpdatedAt(), Instant.class);
        boolean isDeleted = modelMapper.map(carDTO.isDeleted(), boolean.class);
        UUID id = modelMapper.map(carDTO.getCarId(), UUID.class);

        return new CarBuilder()
                .withCarModel(carModel)
                .withCarTarget(carTarget)
                .withColor(color)
                .withId(carDTO.getCarId())
                .withFuel(fuel)
                .withVehicleDrive(vehicleDrive)
                .withInterior(interior)
                .withRudder(rudder)
                .withTransmission(transmission)
                .withWheels(wheels)
                .withIsDeleted(isDeleted)
                .withUpdatedAt(updatedAt)
                .withCreatedAt(createdAt)
                .withId(id)
                .build();
    }

    public CarDTO toDTO(Car car){
        return new CarDTO(
                car.getCarModel().getId(),
                car.getFuel().name(),
                car.getVehicleDrive().name(),
                car.getId(),
                car.getTarget().name(),
                car.getCost().getCost(),
                car.getColor().name(),
                car.getWheels().getId(),
                car.getTransmission().getId(),
                car.getRudder().getId(),
                car.getInterior().getId(),
                car.getCreatedAt().toString(),
                car.getUpdatedAt().toString(),
                car.isDeleted());
    }
}