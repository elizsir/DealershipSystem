package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.application.dto.CarDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarBuilder;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.Fuel;
import ru.elizsir.dealershipSystem.domain.enums.VehicleDrive;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;

import java.awt.*;

@AllArgsConstructor
public class CarMapper {
    private final ModelMapper modelMapper;

    public Car toModel(CarDTO carDTO, CarModel carModel, SparePart wheels, SparePart transmission, SparePart interior, SparePart rudder){
        Fuel fuel = modelMapper.map(carDTO.getFuel(), Fuel.class);
        VehicleDrive vehicleDrive = modelMapper.map(carDTO.getVehicleDrive(), VehicleDrive.class);
        CarTarget carTarget = modelMapper.map(carDTO.getTarget(), CarTarget.class);
        Cost cost = modelMapper.map(carDTO.getCost(), Cost.class);
        Color color = modelMapper.map(carDTO.getColor(), Color.class);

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
                .build();
    }

    public CarDTO toDTO(Car car){
        int[] rgb = {
                car.getColor().getRed(),
                car.getColor().getGreen(),
                car.getColor().getBlue()
        };

        return new CarDTO(
                car.getCarModel().getId(),
                car.getFuel().name(),
                car.getVehicleDrive().name(),
                car.getId(),
                car.getTarget().name(),
                car.getCost().getCost(),
                rgb,
                car.getWheels().getId(),
                car.getTransmission().getId(),
                car.getRudder().getId(),
                car.getInterior().getId());
    }
}