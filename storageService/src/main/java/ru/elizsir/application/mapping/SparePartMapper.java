package ru.elizsir.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.application.dto.request.SparePartRequestDTO;
import ru.elizsir.application.dto.response.SparePartResponseDTO;
import ru.elizsir.domain.entities.cars.CarModel;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;
import ru.elizsir.domain.enums.SparePartCategory;
import ru.elizsir.domain.valueObjects.Cost;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
@AllArgsConstructor
public class SparePartMapper {
    private final ModelMapper modelMapper;

    public SparePartInfo toModel(SparePartRequestDTO sparePartDTO, Set<CarModel> compatibleModels, UUID id){
        Cost cost = modelMapper.map(sparePartDTO.getCost(), Cost.class);
        SparePartCategory sparePartCategory = modelMapper.map(sparePartDTO.getCategory(), SparePartCategory.class);

        return SparePartInfo.builder()
                .category(sparePartCategory)
                .compatibleModels(compatibleModels)
                .cost(cost)
                .model(sparePartDTO.getModel())
                .id(id)
                .build();
    }

    public SparePartResponseDTO toDTO(SparePartInfo sparePart){
        Set<UUID> uuidSet = new HashSet<>();

        for (CarModel model : sparePart.getCompatibleModels()){
            uuidSet.add(model.getId());
        }

        return new SparePartResponseDTO(
                sparePart.getCost().getCost(),
                sparePart.getCategory().name(),
                sparePart.getModel(),
                sparePart.getId(),
                uuidSet,
                sparePart.getCreatedAt().toString(),
                sparePart.getUpdatedAt().toString(),
                sparePart.isDeleted());
    }
}