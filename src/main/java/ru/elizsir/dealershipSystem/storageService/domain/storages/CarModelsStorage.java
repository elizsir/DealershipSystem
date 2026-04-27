package ru.elizsir.dealershipSystem.storageService.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModel;

import java.util.UUID;

@Repository
public interface CarModelsStorage extends JpaRepository<CarModel, UUID>{ }