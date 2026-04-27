package ru.elizsir.dealershipSystem.storageService.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarModelRequestDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarModelResponseDTO;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModelBuilder;
import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.storageService.domain.enums.Body;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Power;

import java.util.UUID;

@Component
@AllArgsConstructor
public class CarModelMapper {
    private final ModelMapper modelMapper;

    public CarModel toModel(CarModelRequestDTO carModelDTO, SparePart wheels, SparePart interior, SparePart rudder, SparePart transmission, UUID id){
        Body body = modelMapper.map(carModelDTO.getBody(), Body.class);
        Power power = modelMapper.map(carModelDTO.getPower(), Power.class);
        EngineCapacity engineCapacity = modelMapper.map(carModelDTO.getEngineCapacity(), EngineCapacity.class);
        Cost baseCost = modelMapper.map(carModelDTO.getBaseCost(), Cost.class);

        return new CarModelBuilder()
                .withBody(body)
                .withBrand(carModelDTO.getBrand())
                .withCost(baseCost)
                .withInterior(interior)
                .withEngineCapacity(engineCapacity)
                .withModel(carModelDTO.getModel())
                .withRudder(rudder)
                .withTransmission(transmission)
                .withWheels(wheels)
                .withPower(power)
                .withId(id)
                .build();
    }

    public CarModelResponseDTO toDTO(CarModel carModel){
        return new CarModelResponseDTO(
                carModel.getBody().name(),
                carModel.getPower().getPower(),
                carModel.getEngineCapacity().getEngineCapacity(),
                carModel.getBrand(),
                carModel.getModel(),
                carModel.getWheels().getId(),
                carModel.getTransmission().getId(),
                carModel.getRudder().getId(),
                carModel.getInterior().getId(),
                carModel.getId(),
                carModel.getBaseCost().getCost(),
                carModel.getCreatedAt().toString(),
                carModel.getUpdatedAt().toString(),
                carModel.isDeleted());
    }
}