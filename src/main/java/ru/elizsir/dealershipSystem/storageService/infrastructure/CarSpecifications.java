package ru.elizsir.dealershipSystem.storageService.infrastructure;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Controller;
import ru.elizsir.dealershipSystem.storageService.application.contracts.models.CarFilterParameters;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.storageService.domain.enums.*;

import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Controller
public class CarSpecifications {
    public Specification<Car> filter(CarFilterParameters filter){
        return (root, query, cb) ->{
            List<Predicate> predicateList = new ArrayList<>();

            if(filter.getMinCost() != null){
                predicateList.add(cb.ge(root.get("cost").get("cost"), filter.getMinCost().getCost()));
            }

            if(filter.getMaxCost() != null){
                predicateList.add(cb.le(root.get("cost").get("cost"), filter.getMaxCost().getCost()));
            }

            if(filter.getMinPower() != null){
                predicateList.add(cb.ge(root.get("carModel").get("power").get("power"), filter.getMinPower().getPower()));
            }

            if(filter.getMaxPower() != null){
                predicateList.add(cb.le(root.get("carModel").get("power").get("power"), filter.getMaxPower().getPower()));
            }

            if(filter.getMinEngineCapacity() != null){
                predicateList.add(cb.ge(root.get("carModel").get("engineCapacity").get("engineCapacity"), filter.getMinEngineCapacity().getEngineCapacity()));
            }

            if(filter.getMaxEngineCapacity() != null){
                predicateList.add(cb.le(root.get("carModel").get("engineCapacity").get("engineCapacity"), filter.getMaxEngineCapacity().getEngineCapacity()));
            }

            if (filter.getBodies() != null && !filter.getBodies().isEmpty()){
                predicateList.add(root.get("carModel").get("body").in(filter.getBodies().stream().map(Body::name).collect(toList())));
            }

            if (filter.getBrands() != null && !filter.getBrands().isEmpty()){
                predicateList.add(root.get("carModel").get("brand").in(filter.getBrands()));
            }

            if (filter.getModels() != null && !filter.getModels().isEmpty()){
                predicateList.add(root.get("carModel").get("model").in(filter.getModels()));
            }

            if (filter.getFuels() != null && !filter.getFuels().isEmpty()){
                predicateList.add(root.get("fuel").in(filter.getFuels().stream().map(Fuel::name).collect(toList())));
            }

            if (filter.getVehicleDrives() != null && !filter.getVehicleDrives().isEmpty()){
                predicateList.add(root.get("vehicleDrive").in(filter.getVehicleDrives().stream().map(VehicleDrive::name).collect(toList())));
            }

            if (filter.getTargets() != null && !filter.getTargets().isEmpty()){
                predicateList.add(root.get("target").in(filter.getTargets().stream().map(CarTarget::name).collect(toList())));
            }

            if (filter.getColors() != null && !filter.getColors().isEmpty()){
                predicateList.add(root.get("color").in(filter.getColors().stream().map(CarColor::name).collect(toList())));
            }

            if (filter.getTransmissions() != null && !filter.getTransmissions().isEmpty()){
                predicateList.add(root.get("transmission").in(filter.getTransmissions()));
            }

            predicateList.add(cb.isFalse(root.get("isDeleted")));

            return cb.and(predicateList.toArray(new Predicate[predicateList.size()]));
        };
    }
}