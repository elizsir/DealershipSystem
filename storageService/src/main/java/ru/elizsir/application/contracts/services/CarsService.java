package ru.elizsir.application.contracts.services;

import ru.elizsir.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.application.dto.request.CarRequestDTO;
import ru.elizsir.application.dto.request.CheckOrderCarRequestDTO;
import ru.elizsir.application.dto.request.CheckTestDriveCarRequestDTO;
import ru.elizsir.application.dto.response.CarResponseDTO;

import java.util.List;
import java.util.UUID;

public interface CarsService {
    CarResponseDTO createCar(CarRequestDTO carDTO);
    CarResponseDTO updateCar(UUID id, CarRequestDTO carDTO);
    void deleteCarById(UUID id);
    CarResponseDTO restoreCarById(UUID id);
    CarResponseDTO findCarById(UUID id);
    List<CarResponseDTO> findAllCars(CarFilterRequestDTO carFilterDTO);

    CarResponseDTO addCarForTestDrive(UUID id);
    void deleteCarForTestDriveById(UUID id);
    List<CarResponseDTO> findAllCarsForTestDrives(CarFilterRequestDTO carFilterDTO);
    CarResponseDTO findCarForTestDriveById(UUID id);

    void checkTestDriveCar(CheckTestDriveCarRequestDTO checkTestDriveCarRequestDTO);
    void checkOrderCar(CheckOrderCarRequestDTO checkOrderCarRequestDTO);
}
