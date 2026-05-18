package ru.elizsir.application.contracts.grps;

import ru.elizsir.application.dto.response.CarResponseDTO;

import java.util.List;

public interface CarsStorageClient {
    List<CarResponseDTO> getAvailableCars();
    CarResponseDTO getCarById(String id);
}