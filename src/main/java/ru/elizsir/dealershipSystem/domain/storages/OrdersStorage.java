package ru.elizsir.dealershipSystem.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;

import java.util.UUID;

@Repository
public interface OrdersStorage extends JpaRepository<Order, UUID>, JpaSpecificationExecutor<Order> { }