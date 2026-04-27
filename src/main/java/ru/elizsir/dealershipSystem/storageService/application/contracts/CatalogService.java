package ru.elizsir.dealershipSystem.storageService.application.contracts;

import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarModelRequestDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarRequestDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.request.SparePartRequestDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarModelResponseDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.response.SparePartResponseDTO;

import java.util.List;
import java.util.UUID;

public interface CatalogService{
    CarResponseDTO createCar(CarRequestDTO carDTO);
    CarResponseDTO updateCar(UUID id, CarRequestDTO carDTO);
    void deleteCarById(UUID id);
    CarResponseDTO restoreCarById(UUID id);
    CarResponseDTO findCarById(UUID id);
    List<CarResponseDTO> findAllCars(CarFilterRequestDTO carFilterDTO);


    SparePartResponseDTO createSparePart(SparePartRequestDTO sparePartDTO);
    SparePartResponseDTO updateSparePart(UUID id, SparePartRequestDTO sparePartDTO);
    void deleteSparePartById(UUID id);
    SparePartResponseDTO restoreSparePartById(UUID id);
    SparePartResponseDTO findSparePartById(UUID id);
    List<SparePartResponseDTO> findAllSpareParts();


    CarModelResponseDTO createCarModel(CarModelRequestDTO carModelDTO);
    CarModelResponseDTO updateCarModel(UUID id, CarModelRequestDTO carModelDTO);
    void deleteCarModelById(UUID id);
    CarModelResponseDTO restoreCarModelById(UUID id);
    CarModelResponseDTO findCarModelById(UUID id);
    List<CarModelResponseDTO> findAllCarModels();

    CarResponseDTO addCarForTestDrive(UUID id);
    void deleteCarForTestDriveById(UUID id);
    List<CarResponseDTO> findAllCarsForTestDrives(CarFilterRequestDTO carFilterDTO);
    CarResponseDTO findCarForTestDriveById(UUID id);
}