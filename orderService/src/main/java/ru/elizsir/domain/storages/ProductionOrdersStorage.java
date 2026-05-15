package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.elizsir.domain.entities.orders.ProductionOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductionOrdersStorage extends JpaRepository<ProductionOrder, UUID> {
    Optional<ProductionOrder> findByIdAndIsDeletedFalse(UUID id);
    List<ProductionOrder> findAllByIsDeletedFalse();
}