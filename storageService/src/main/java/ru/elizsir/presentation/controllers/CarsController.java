package ru.elizsir.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.application.contracts.services.CarsService;
import ru.elizsir.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.application.dto.request.CarRequestDTO;
import ru.elizsir.application.dto.response.CarResponseDTO;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/cars")
public class CarsController {
    private final CarsService carsService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<CarResponseDTO> createCar(@RequestBody CarRequestDTO carDTO) {
        return new ResponseEntity<>(carsService.createCar(carDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<CarResponseDTO> updateCar(@PathVariable UUID id, @RequestBody CarRequestDTO carDTO) {
        return new ResponseEntity<>(carsService.updateCar(id, carDTO), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> deleteCarById(@PathVariable UUID id) {
        carsService.deleteCarById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<CarResponseDTO> restoreCarById(@PathVariable UUID id) {
        return new ResponseEntity<>(carsService.restoreCarById(id), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CarResponseDTO> findCarById(@PathVariable UUID id) {
        return new ResponseEntity<>(carsService.findCarById(id), HttpStatus.OK);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CarResponseDTO>> findAllCars(@ModelAttribute CarFilterRequestDTO carFilterDTO) {
        return new ResponseEntity<>(carsService.findAllCars(carFilterDTO), HttpStatus.OK);
    }


    @PutMapping("/test-drive/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'MANAGER')")
    public ResponseEntity<CarResponseDTO> addCarForTestDrive(@PathVariable UUID id) {
        return new ResponseEntity<>(carsService.addCarForTestDrive(id), HttpStatus.OK);
    }

    @DeleteMapping("/test-drive/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deleteCarForTestDriveById(@PathVariable UUID id) {
        carsService.deleteCarForTestDriveById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/test-drives")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CarResponseDTO>> findAllCarsForTestDrives(@ModelAttribute CarFilterRequestDTO carFilterDTO) {
        return new ResponseEntity<>(carsService.findAllCarsForTestDrives(carFilterDTO), HttpStatus.OK);
    }

    @GetMapping("/test-drives/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CarResponseDTO> findCarForTestDriveById(@PathVariable UUID id) {
        return new ResponseEntity<>(carsService.findCarForTestDriveById(id), HttpStatus.OK);
    }
}