package ru.elizsir.application.contracts.services;

import ru.elizsir.application.dto.request.CarModelRequestDTO;
import ru.elizsir.application.dto.response.CarModelResponseDTO;

import java.util.List;
import java.util.UUID;

public interface CarModelsService {
    CarModelResponseDTO createCarModel(CarModelRequestDTO carModelDTO);
    CarModelResponseDTO updateCarModel(UUID id, CarModelRequestDTO carModelDTO);
    void deleteCarModelById(UUID id);
    CarModelResponseDTO restoreCarModelById(UUID id);
    CarModelResponseDTO findCarModelById(UUID id);
    List<CarModelResponseDTO> findAllCarModels();
}
