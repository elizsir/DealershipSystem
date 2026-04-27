package ru.elizsir.dealershipSystem.storageService.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.Car;

import java.util.UUID;

@Repository
public interface CarsStorage extends JpaRepository<Car, UUID>, JpaSpecificationExecutor<Car> { }