package ru.elizsir.dealershipSystem.storageService.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;

import java.util.UUID;

@Repository
public interface SparePartsStorage extends JpaRepository<SparePart, UUID>{ }