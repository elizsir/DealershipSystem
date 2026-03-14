package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.SparePartsStorage;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemorySpareParts implements SparePartsStorage {
    private Map<UUID, SparePart> spareParts;

    @Override
    public SparePart save(SparePart sparePart) {
        if (sparePart.getId() == null) {
            SparePart newSparePart = SparePart.builder()
                    .createdAt(Instant.now())
                    .id(UUID.randomUUID())
                    .category(sparePart.getCategory())
                    .compatibleModels(sparePart.getCompatibleModels())
                    .cost(sparePart.getCost())
                    .model(sparePart.getModel())
                    .build();

            spareParts.put(newSparePart.getId(), newSparePart);
            return newSparePart;
        } else{
            SparePart newSparePart = SparePart.builder()
                    .createdAt(sparePart.getCreatedAt())
                    .updatedAt(Instant.now())
                    .isDeleted(sparePart.isDeleted())
                    .id(UUID.randomUUID())
                    .category(sparePart.getCategory())
                    .compatibleModels(sparePart.getCompatibleModels())
                    .cost(sparePart.getCost())
                    .model(sparePart.getModel())
                    .build();

            spareParts.put(newSparePart.getId(), newSparePart);
            return newSparePart;
        }
    }

    @Override
    public void deleteById(UUID id) {
        for (SparePart sparePart : spareParts.values()){
            if (sparePart.getId() == id && !sparePart.isDeleted()){
                sparePart.setDeleted(true);
                return;
            }
        }
    }

    @Override
    public Optional<SparePart> findById(UUID id) {
        for (SparePart sparePart : spareParts.values()){
            if (sparePart.getId() == id && !sparePart.isDeleted()){
                return Optional.of(sparePart);
            }
        }

        return Optional.empty();
    }

    @Override
    public List<SparePart> findAll() {
        return spareParts.values().stream().filter(sparePart -> !sparePart.isDeleted()).toList();
    }
}