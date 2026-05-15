package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.elizsir.domain.entities.orders.AssemblyStockOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssemblyStockOrderStorage extends JpaRepository<AssemblyStockOrder, UUID> {
    Optional<AssemblyStockOrder> findByIdAndIsDeletedFalse(UUID id);
    List<AssemblyStockOrder> findAllByIsDeletedFalse();
}
