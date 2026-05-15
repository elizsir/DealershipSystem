package ru.elizsir.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.application.contracts.services.CarModelsService;
import ru.elizsir.application.dto.request.CarModelRequestDTO;
import ru.elizsir.application.dto.response.CarModelResponseDTO;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/car-models")
public class CarModelsController {
    private final CarModelsService carModelsService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<CarModelResponseDTO> addCarModel(@RequestBody CarModelRequestDTO carModelDTO){
        return new ResponseEntity<>(carModelsService.createCarModel(carModelDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<CarModelResponseDTO> updateCarModel(@PathVariable UUID id, @RequestBody CarModelRequestDTO carModelDTO){
        return new ResponseEntity<>(carModelsService.updateCarModel(id, carModelDTO), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> deleteCarModelById(@PathVariable UUID id){
        carModelsService.deleteCarModelById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<CarModelResponseDTO> restoreCarModelById(@PathVariable UUID id){
        return new ResponseEntity<>(carModelsService.restoreCarModelById(id), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CarModelResponseDTO> findCarModelById(@PathVariable UUID id){
        return  new ResponseEntity<>(carModelsService.findCarModelById(id), HttpStatus.OK);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CarModelResponseDTO>> findAllCarModels(){
        return new ResponseEntity<>(carModelsService.findAllCarModels(), HttpStatus.OK);
    }
}
