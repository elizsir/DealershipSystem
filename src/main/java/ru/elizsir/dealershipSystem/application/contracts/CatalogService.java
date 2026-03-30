package ru.elizsir.dealershipSystem.application.contracts;

import ru.elizsir.dealershipSystem.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.CarModelRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.CarRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.SparePartRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarModelResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.SparePartResponseDTO;

import java.util.List;
import java.util.UUID;

public interface CatalogService{
    CarResponseDTO saveCar(UUID id, CarRequestDTO carDTO);
    void deleteCarById(UUID id);
    CarResponseDTO restoreCarById(UUID id);
    CarResponseDTO findCarById(UUID id);
    List<CarResponseDTO> findAllCars(CarFilterRequestDTO carFilterDTO);


    SparePartResponseDTO saveSparePart(UUID id, SparePartRequestDTO sparePartDTO);
    void deleteSparePartById(UUID id);
    SparePartResponseDTO restoreSparePartById(UUID id);
    SparePartResponseDTO findSparePartById(UUID id);
    List<SparePartResponseDTO> findAllSpareParts();

    CarModelResponseDTO saveCarModel(UUID id, CarModelRequestDTO carModelDTO);
    void deleteCarModelById(UUID id);
    CarModelResponseDTO restoreCarModelById(UUID id);
    CarModelResponseDTO findCarModelById(UUID id);
    List<CarModelResponseDTO> findAllCarModels();
}