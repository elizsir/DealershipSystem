package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ru.elizsir.domain.entities.cars.Car;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarsStorage extends JpaRepository<Car, UUID>, JpaSpecificationExecutor<Car> {
    Optional<Car> findByIdAndIsDeletedFalse(UUID id);
    List<Car> findAllByIsDeletedFalse();
}