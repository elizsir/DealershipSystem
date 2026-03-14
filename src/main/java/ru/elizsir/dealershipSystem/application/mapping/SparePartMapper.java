package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.application.dto.SparePartDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.enums.SparePartCategory;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
public class SparePartMapper {
    private final ModelMapper modelMapper;

    public SparePart toModel(SparePartDTO sparePartDTO, Set<CarModel> compatibleModels){
        Cost cost = modelMapper.map(sparePartDTO.getCost(), Cost.class);
        SparePartCategory sparePartCategory = modelMapper.map(sparePartDTO.getModel(), SparePartCategory.class);
        UUID id = sparePartDTO.getSparePartId();
        Instant createdAt = modelMapper.map(sparePartDTO.getCreatedAt(), Instant.class);
        Instant updatedAt = modelMapper.map(sparePartDTO.getUpdatedAt(), Instant.class);
        boolean isDeleted = modelMapper.map(sparePartDTO.isDeleted(), boolean.class);

        return SparePart.builder()
                .updatedAt(updatedAt)
                .id(id)
                .isDeleted(isDeleted)
                .createdAt(createdAt)
                .category(sparePartCategory)
                .compatibleModels(compatibleModels)
                .cost(cost)
                .model(sparePartDTO.getModel())
                .build();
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
                uuidSet,
                sparePart.getCreatedAt().toString(),
                sparePart.getUpdatedAt().toString(),
                sparePart.isDeleted());
    }
}