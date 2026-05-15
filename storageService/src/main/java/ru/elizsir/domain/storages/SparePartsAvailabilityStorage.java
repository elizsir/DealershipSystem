package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.elizsir.domain.entities.spareParts.SparePartAvailability;

import java.util.UUID;

public interface SparePartsAvailabilityStorage extends JpaRepository<SparePartAvailability, UUID> {
}
