package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.application.dto.CarModelDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModelBuilder;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.enums.Body;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.domain.valueObjects.Power;

@AllArgsConstructor
public class CarModelMapper {
    private final ModelMapper modelMapper;

    public CarModel toModel(CarModelDTO carModelDTO, SparePart wheels, SparePart interior, SparePart rudder, SparePart transmission){
        Body body = modelMapper.map(carModelDTO.getBody(), Body.class);
        Power power = modelMapper.map(carModelDTO.getPower(), Power.class);
        EngineCapacity engineCapacity = modelMapper.map(carModelDTO.getEngineCapacity(), EngineCapacity.class);
        Cost baseCost = modelMapper.map(carModelDTO.getBaseCost(), Cost.class);

        return new CarModelBuilder()
                .withBody(body)
                .withBrand(carModelDTO.getBrand())
                .withCost(baseCost)
                .withId(carModelDTO.getCarModelId())
                .withInterior(interior)
                .withEngineCapacity(engineCapacity)
                .withModel(carModelDTO.getModel())
                .withRudder(rudder)
                .withTransmission(transmission)
                .withWheels(wheels)
                .withPower(power)
                .build();
    }

    public CarModelDTO toDTO(CarModel carModel){
        return new CarModelDTO(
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
                carModel.getBaseCost().getCost());
    }
}