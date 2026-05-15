package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.elizsir.domain.entities.cars.CarModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarModelsStorage extends JpaRepository<CarModel, UUID>{
    Optional<CarModel> findByIdAndIsDeletedFalse(UUID id);
    List<CarModel> findAllByIsDeletedFalse();
}