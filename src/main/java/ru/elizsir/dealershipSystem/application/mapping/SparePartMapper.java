package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.application.dto.SparePartDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.enums.SparePartCategory;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
public class SparePartMapper {
    private final ModelMapper modelMapper;

    public SparePart toModel(SparePartDTO sparePartDTO, Set<CarModel> compatibleModels){
        Cost cost = modelMapper.map(sparePartDTO.getCost(), Cost.class);
        SparePartCategory sparePartCategory = modelMapper.map(sparePartDTO.getModel(), SparePartCategory.class);

        return new SparePart(cost, sparePartCategory, sparePartDTO.getModel(), sparePartDTO.getSparePartId(), compatibleModels);
    }

    public SparePartDTO toDTO(SparePart sparePart){
        Set<UUID> uuidSet = new HashSet<>();

        for (CarModel model : sparePart.getCompatibleModels()){
            uuidSet.add(model.getId());
        }

        return new SparePartDTO(
                sparePart.getCost().getCost(),
                sparePart.getCategory().name(),
                sparePart.getModel(),
                sparePart.getId(),
                uuidSet);
    }
}