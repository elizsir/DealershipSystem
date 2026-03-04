package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;

import java.util.List;
import java.util.UUID;

public interface SparePartsStorage {
    void add(SparePart sparePart);
    void delete(UUID id);
    SparePart findByID(UUID id);
    List<SparePart> findAll();
}