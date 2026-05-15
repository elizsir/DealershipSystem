package ru.elizsir.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.application.dto.request.CarModelRequestDTO;
import ru.elizsir.application.dto.response.CarModelResponseDTO;
import ru.elizsir.domain.entities.cars.CarModel;
import ru.elizsir.domain.entities.cars.CarModelBuilder;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;
import ru.elizsir.domain.enums.Body;
import ru.elizsir.domain.enums.Fuel;
import ru.elizsir.domain.enums.VehicleDrive;
import ru.elizsir.domain.valueObjects.Cost;
import ru.elizsir.domain.valueObjects.EngineCapacity;
import ru.elizsir.domain.valueObjects.Power;

import java.util.UUID;

@Component
@AllArgsConstructor
public class CarModelMapper {
    private final ModelMapper modelMapper;

    public CarModel toModel(CarModelRequestDTO carModelDTO, SparePartInfo wheels, SparePartInfo interior, SparePartInfo rudder, SparePartInfo transmission, UUID id){
        Fuel fuel = modelMapper.map(carModelDTO.getFuel(), Fuel.class);
        VehicleDrive vehicleDrive = modelMapper.map(carModelDTO.getVehicleDrive(), VehicleDrive.class);
        Body body = modelMapper.map(carModelDTO.getBody(), Body.class);
        Power power = modelMapper.map(carModelDTO.getPower(), Power.class);
        EngineCapacity engineCapacity = modelMapper.map(carModelDTO.getEngineCapacity(), EngineCapacity.class);
        Cost baseCost = modelMapper.map(carModelDTO.getBaseCost(), Cost.class);

        return new CarModelBuilder()
                .withBody(body)
                .withBrand(carModelDTO.getBrand())
                .withFuel(fuel)
                .withVehicleDrive(vehicleDrive)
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
                carModel.getFuel().name(),
                carModel.getVehicleDrive().name(),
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