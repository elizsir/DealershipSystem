package ru.elizsir.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.application.dto.request.CarRequestDTO;
import ru.elizsir.application.dto.response.CarResponseDTO;
import ru.elizsir.domain.entities.cars.Car;
import ru.elizsir.domain.entities.cars.CarBuilder;
import ru.elizsir.domain.entities.cars.CarModel;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;
import ru.elizsir.domain.enums.CarColor;
import ru.elizsir.domain.enums.CarTarget;

import java.util.UUID;

@Component
@AllArgsConstructor
public class CarMapper {
    private final ModelMapper modelMapper;

    public Car toModel(CarRequestDTO carDTO, CarModel carModel, SparePartInfo wheels, SparePartInfo transmission, SparePartInfo interior, SparePartInfo rudder, UUID id){
        CarTarget carTarget = modelMapper.map(carDTO.getTarget(), CarTarget.class);
        CarColor color = modelMapper.map(carDTO.getColor(), CarColor.class);

        return new CarBuilder()
                .withCarModel(carModel)
                .withCarTarget(carTarget)
                .withColor(color)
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