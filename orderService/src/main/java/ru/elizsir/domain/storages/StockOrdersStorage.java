package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.elizsir.domain.entities.orders.StockOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StockOrdersStorage extends JpaRepository<StockOrder, UUID> {
    Optional<StockOrder> findByIdAndIsDeletedFalse(UUID id);
    List<StockOrder> findAllByIsDeletedFalse();
}