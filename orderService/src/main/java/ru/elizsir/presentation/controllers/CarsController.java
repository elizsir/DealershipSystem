package ru.elizsir.presentation.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.application.contracts.grps.CarsStorageClient;
import ru.elizsir.application.dto.response.CarResponseDTO;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cars")
@RequiredArgsConstructor
public class CarsController {

    private final CarsStorageClient carsStorageClient;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public List<CarResponseDTO> getAvailableCars() {
        return carsStorageClient.getAvailableCars();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public CarResponseDTO getCarById(@PathVariable String id) {
        return carsStorageClient.getCarById(id);
    }
}