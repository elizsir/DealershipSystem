package ru.elizsir.dealershipSystem.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.dealershipSystem.application.contracts.CatalogService;
import ru.elizsir.dealershipSystem.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.CarModelRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.CarRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.SparePartRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarModelResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.SparePartResponseDTO;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/catalog")
public class CatalogController {
    private final CatalogService catalogService;

    @PostMapping("/cars")
    public ResponseEntity<CarResponseDTO> addCar(@RequestBody CarRequestDTO carDTO){
        return new ResponseEntity<>(catalogService.saveCar(null, carDTO), HttpStatus.CREATED);
    }

    @PutMapping("/cars/{id}")
    public ResponseEntity<CarResponseDTO> updateCar(@PathVariable UUID id, @RequestBody CarRequestDTO carDTO){
        return new ResponseEntity<>(catalogService.saveCar(id, carDTO), HttpStatus.OK);
    }

    @DeleteMapping("/cars/{id}")
    public ResponseEntity<Void> deleteCarById(@PathVariable UUID id){
        catalogService.deleteCarById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/cars/{id}")
    public ResponseEntity<CarResponseDTO> restoreCarById(@PathVariable UUID id){
        return new ResponseEntity<>(catalogService.restoreCarById(id), HttpStatus.OK);
    }

    @GetMapping("/cars/{id}")
    public ResponseEntity<CarResponseDTO> findCarById(@PathVariable UUID id){
        return new ResponseEntity<>(catalogService.findCarById(id), HttpStatus.OK);
    }

    @GetMapping("/cars")
    public ResponseEntity<List<CarResponseDTO>> findAllCars(@ModelAttribute CarFilterRequestDTO carFilterDTO){
        return new ResponseEntity<>(catalogService.findAllCars(carFilterDTO), HttpStatus.OK);
    }

    @PostMapping("/spare-parts")
    public ResponseEntity<SparePartResponseDTO> addSparePart(@RequestBody SparePartRequestDTO sparePartDTO){
        return new ResponseEntity<>(catalogService.saveSparePart(null, sparePartDTO), HttpStatus.CREATED);
    }

    @PutMapping("/spare-parts/{id}")
    public ResponseEntity<SparePartResponseDTO> updateSparePart(@PathVariable UUID id, @RequestBody SparePartRequestDTO sparePartDTO){
        return new ResponseEntity<>(catalogService.saveSparePart(id, sparePartDTO), HttpStatus.OK);
    }

    @DeleteMapping("/spare-parts/{id}")
    public ResponseEntity<Void> deleteSparePartById(@PathVariable("id") UUID id){
        catalogService.deleteSparePartById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/spare-parts/{id}")
    public ResponseEntity<SparePartResponseDTO> restoreSparePartById(@PathVariable("id") UUID id){
        return new ResponseEntity<>(catalogService.restoreSparePartById(id), HttpStatus.OK);
    }

    @GetMapping("/spare-parts/{id}")
    public ResponseEntity<SparePartResponseDTO> findSparePartById(@PathVariable("id") UUID id){
        return new ResponseEntity<>(catalogService.findSparePartById(id), HttpStatus.OK);
    }

    @GetMapping("/spare-parts")
    public ResponseEntity<List<SparePartResponseDTO>> findAllSpareParts(){
        return new ResponseEntity<>(catalogService.findAllSpareParts(), HttpStatus.OK);
    }


    @PostMapping("/car-models")
    public ResponseEntity<CarModelResponseDTO> addCarModel(@RequestBody CarModelRequestDTO carModelDTO){
        return new ResponseEntity<>(catalogService.saveCarModel(null, carModelDTO), HttpStatus.CREATED);
    }

    @PutMapping("/car-models/{id}")
    public ResponseEntity<CarModelResponseDTO> updateCarModel(@PathVariable UUID id, @RequestBody CarModelRequestDTO carModelDTO){
        return new ResponseEntity<>(catalogService.saveCarModel(id, carModelDTO), HttpStatus.OK);
    }

    @DeleteMapping("/car-models/{id}")
    public ResponseEntity<Void> deleteCarModelById(@PathVariable UUID id){
        catalogService.deleteCarModelById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/car-models/{id}")
    public ResponseEntity<CarModelResponseDTO> restoreCarModelById(@PathVariable UUID id){
        return new ResponseEntity<>(catalogService.restoreCarModelById(id), HttpStatus.OK);
    }

    @GetMapping("/car-models/{id}")
    public ResponseEntity<CarModelResponseDTO> findCarModelById(@PathVariable UUID id){
        return  new ResponseEntity<>(catalogService.findCarModelById(id), HttpStatus.OK);
    }

    @GetMapping("/car-models")
    public ResponseEntity<List<CarModelResponseDTO>> findAllCarModels(){
        return new ResponseEntity<>(catalogService.findAllCarModels(), HttpStatus.OK);
    }
}