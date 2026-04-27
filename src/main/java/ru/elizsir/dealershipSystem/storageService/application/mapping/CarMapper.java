package ru.elizsir.dealershipSystem.storageService.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarRequestDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarBuilder;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.storageService.domain.enums.CarColor;
import ru.elizsir.dealershipSystem.storageService.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.storageService.domain.enums.Fuel;
import ru.elizsir.dealershipSystem.storageService.domain.enums.VehicleDrive;

import java.util.UUID;

@Component
@AllArgsConstructor
public class CarMapper {
    private final ModelMapper modelMapper;

    public Car toModel(CarRequestDTO carDTO, CarModel carModel, SparePart wheels, SparePart transmission, SparePart interior, SparePart rudder, UUID id){
        Fuel fuel = modelMapper.map(carDTO.getFuel(), Fuel.class);
        VehicleDrive vehicleDrive = modelMapper.map(carDTO.getVehicleDrive(), VehicleDrive.class);
        CarTarget carTarget = modelMapper.map(carDTO.getTarget(), CarTarget.class);
        CarColor color = modelMapper.map(carDTO.getColor(), CarColor.class);

        return new CarBuilder()
                .withCarModel(carModel)
                .withCarTarget(carTarget)
                .withColor(color)
                .withFuel(fuel)
                .withVehicleDrive(vehicleDrive)
                .withInterior(interior)
                .withRudder(rudder)
                .withTransmission(transmission)
                .withWheels(wheels)
                .withId(id)
                .build();
    }

    public CarResponseDTO toDTO(Car car){
        return new CarResponseDTO(
                car.getCarModel().getId(),
                car.getFuel().name(),
                car.getVehicleDrive().name(),
                car.getId(),
                car.getTarget().name(),
                car.getCost().getCost(),
                car.getColor().name(),
                (car.getWheels().getId() == null) ? car.getCarModel().getWheels().getId() : car.getWheels().getId(),
                (car.getTransmission().getId() == null) ? car.getCarModel().getTransmission().getId() : car.getTransmission().getId(),
                (car.getRudder().getId() == null) ? car.getCarModel().getRudder().getId() : car.getRudder().getId(),
                (car.getInterior().getId() == null) ? car.getCarModel().getInterior().getId() : car.getInterior().getId(),
                car.getCreatedAt().toString(),
                car.getUpdatedAt().toString(),
                car.isDeleted());
    }
}