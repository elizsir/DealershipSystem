package ru.elizsir.dealershipSystem.domain.storages;

import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SparePartsStorage{
    SparePart save(SparePart sparePart);
    void deleteById(UUID id);
    Optional<SparePart> findById(UUID id);
    List<SparePart> findAll();
}