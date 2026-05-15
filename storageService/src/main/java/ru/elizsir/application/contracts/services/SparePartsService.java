package ru.elizsir.application.contracts.services;

import ru.elizsir.application.dto.request.CheckSparePartsRequestDTO;
import ru.elizsir.application.dto.request.SparePartRequestDTO;
import ru.elizsir.application.dto.response.SparePartAvailabilityResponseDTO;
import ru.elizsir.application.dto.response.SparePartResponseDTO;

import java.util.List;
import java.util.UUID;

public interface SparePartsService{

    SparePartResponseDTO createSparePart(SparePartRequestDTO sparePartDTO);
    SparePartAvailabilityResponseDTO addSparePart(UUID sparePartInfoId);
    SparePartResponseDTO updateSparePart(UUID id, SparePartRequestDTO sparePartDTO);
    void deleteSparePartById(UUID id);
    SparePartResponseDTO restoreSparePartById(UUID id);
    SparePartResponseDTO findSparePartById(UUID id);
    List<SparePartResponseDTO> findAllSpareParts();

    void checkSpareParts(CheckSparePartsRequestDTO checkSparePartsRequestDTO);
}