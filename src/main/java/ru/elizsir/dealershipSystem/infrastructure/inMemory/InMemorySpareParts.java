package ru.elizsir.dealershipSystem.infrastructure.inMemory;

import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.SparePartsStorage;

import java.util.List;
import java.util.UUID;

public class InMemorySpareParts implements SparePartsStorage {
    private List<SparePart> spareParts;

    @Override
    public void add(SparePart sparePart) {
        spareParts.add(sparePart);
    }

    @Override
    public void delete(UUID id) {
        if (!spareParts.removeIf(sparePart -> sparePart.getId() == id)){
            throw new SearchException("This spare part is not found");
        }
    }

    @Override
    public SparePart findByID(UUID id) {
        for (SparePart sparePart : spareParts){
            if (sparePart.getId() == id){
                return sparePart;
            }
        }

        throw new SearchException("This spare part is not found");
    }

    @Override
    public List<SparePart> findAll() {
        return spareParts;
    }
}