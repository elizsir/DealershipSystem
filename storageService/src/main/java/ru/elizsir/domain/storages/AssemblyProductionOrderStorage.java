package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.elizsir.domain.entities.orders.AssemblyProductionOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssemblyProductionOrderStorage extends JpaRepository<AssemblyProductionOrder, UUID> {
    Optional<AssemblyProductionOrder> findByIdAndIsDeletedFalse(UUID id);
    List<AssemblyProductionOrder> findALlByIsDeletedFalse();
}
