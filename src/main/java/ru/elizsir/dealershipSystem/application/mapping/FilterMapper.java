package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.application.contracts.models.FilterParameters;
import ru.elizsir.dealershipSystem.application.dto.CarFilterDTO;
import ru.elizsir.dealershipSystem.domain.enums.Body;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.Fuel;
import ru.elizsir.dealershipSystem.domain.enums.VehicleDrive;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.domain.valueObjects.Power;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
public class FilterMapper {
    private final ModelMapper modelMapper;

    public FilterParameters toModel(CarFilterDTO carFilterDTO){
        Cost minCost = carFilterDTO.getMinCost() != null ? modelMapper.map(carFilterDTO.getMinCost(), Cost.class) : new Cost(0.0);
        Cost maxCost =  carFilterDTO.getMaxCost() != null ? modelMapper.map(carFilterDTO.getMaxCost(), Cost.class) : new Cost(0.0);
        List<Body> bodies = carFilterDTO.getBodies() != null ? carFilterDTO.getBodies().stream().map(body -> modelMapper.map(body, Body.class)).collect(Collectors.toList()) : null;
        List<Fuel> fuels = carFilterDTO.getFuels() != null ? carFilterDTO.getFuels().stream().map(fuel -> modelMapper.map(fuel, Fuel.class)).collect(Collectors.toList()) : null;
        Power minPower = carFilterDTO.getMinPower() != null ? modelMapper.map(carFilterDTO.getMinPower(), Power.class) : new Power(0);
        Power maxPower = carFilterDTO.getMaxPower() != null ? modelMapper.map(carFilterDTO.getMaxPower(), Power.class) : new Power(Integer.MAX_VALUE);
        EngineCapacity minEngineCapacity = carFilterDTO.getMinEngineCapacity() != null ? modelMapper.map(carFilterDTO.getMinEngineCapacity(), EngineCapacity.class) : new EngineCapacity(0);
        EngineCapacity maxEngineCapacity = carFilterDTO.getMaxEngineCapacity() != null ? modelMapper.map(carFilterDTO.getMaxEngineCapacity(), EngineCapacity.class) : new EngineCapacity(Integer.MAX_VALUE);
        List<VehicleDrive> vehicleDrives = carFilterDTO.getVehicleDrives() != null ? carFilterDTO.getVehicleDrives().stream().map(vehicleDrive -> modelMapper.map(vehicleDrive, VehicleDrive.class)).collect(Collectors.toList()) : null;
        List<CarTarget> targets = carFilterDTO.getTargets() != null ?  carFilterDTO.getTargets().stream().map(target -> modelMapper.map(target, CarTarget.class)).collect(Collectors.toList()) : null;
        List<Color> colors = carFilterDTO.getColors() != null ?  carFilterDTO.getColors().stream().map(color -> modelMapper.map(color, Color.class)).collect(Collectors.toList()) : null;

        return new FilterParameters(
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