package ru.elizsir.dealershipSystem.storageService.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.storageService.application.contracts.models.CarFilterParameters;
import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.dealershipSystem.storageService.domain.enums.*;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Power;

import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class CarFilterMapper {
    private final ModelMapper modelMapper;

    public CarFilterParameters toModel(CarFilterRequestDTO carFilterDTO){
        Cost minCost = carFilterDTO.getMinCost() != null ? modelMapper.map(carFilterDTO.getMinCost(), Cost.class) : null;
        Cost maxCost =  carFilterDTO.getMaxCost() != null ? modelMapper.map(carFilterDTO.getMaxCost(), Cost.class) : null;
        List<Body> bodies = carFilterDTO.getBodies() != null ? carFilterDTO.getBodies().stream().map(body -> modelMapper.map(body, Body.class)).collect(Collectors.toList()) : null;
        List<Fuel> fuels = carFilterDTO.getFuels() != null ? carFilterDTO.getFuels().stream().map(fuel -> modelMapper.map(fuel, Fuel.class)).collect(Collectors.toList()) : null;
        Power minPower = carFilterDTO.getMinPower() != null ? modelMapper.map(carFilterDTO.getMinPower(), Power.class) : null;
        Power maxPower = carFilterDTO.getMaxPower() != null ? modelMapper.map(carFilterDTO.getMaxPower(), Power.class) : null;
        EngineCapacity minEngineCapacity = carFilterDTO.getMinEngineCapacity() != null ? modelMapper.map(carFilterDTO.getMinEngineCapacity(), EngineCapacity.class) : null;
        EngineCapacity maxEngineCapacity = carFilterDTO.getMaxEngineCapacity() != null ? modelMapper.map(carFilterDTO.getMaxEngineCapacity(), EngineCapacity.class) : null;
        List<VehicleDrive> vehicleDrives = carFilterDTO.getVehicleDrives() != null ? carFilterDTO.getVehicleDrives().stream().map(vehicleDrive -> modelMapper.map(vehicleDrive, VehicleDrive.class)).collect(Collectors.toList()) : null;
        List<CarTarget> targets = carFilterDTO.getTargets() != null ?  carFilterDTO.getTargets().stream().map(target -> modelMapper.map(target, CarTarget.class)).collect(Collectors.toList()) : null;
        List<CarColor> colors = carFilterDTO.getColors() != null ?  carFilterDTO.getColors().stream().map(color -> modelMapper.map(color, CarColor.class)).collect(Collectors.toList()) : null;

        return new CarFilterParameters(
                minCost,
                maxCost,
                carFilterDTO.getBrands(),
                carFilterDTO.getModels(),
                bodies,
                fuels,
                minPower,
                maxPower,
                minEngineCapacity,
                maxEngineCapacity,
                vehicleDrives,
                targets,
                colors,
                carFilterDTO.getTransmissions()
        );
    }
}