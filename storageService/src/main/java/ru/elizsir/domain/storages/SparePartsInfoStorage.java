package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SparePartsInfoStorage extends JpaRepository<SparePartInfo, UUID>{
    Optional<SparePartInfo> findByIdAndIsDeletedFalse(UUID id);
    List<SparePartInfo> findAllByIsDeletedFalse();
}