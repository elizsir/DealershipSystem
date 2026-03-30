package ru.elizsir.dealershipSystem.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.dealershipSystem.application.contracts.TestDrivesService;
import ru.elizsir.dealershipSystem.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.TestDriveResponseDTO;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/test-drives")
public class TestDrivesController {
    private final TestDrivesService testDrivesService;

    @PostMapping("/requests")
    public ResponseEntity<TestDriveResponseDTO> addTestDriveRequest(@RequestBody TestDriveRequestDTO testDriveRequestDTO){
        return new ResponseEntity<>(testDrivesService.saveTestDriveRequest(null, testDriveRequestDTO), HttpStatus.CREATED);
    }

    @PutMapping("/requests/{id}")
    public ResponseEntity<TestDriveResponseDTO> updateTestDriveRequest(@PathVariable UUID id, @RequestBody TestDriveRequestDTO testDriveRequestDTO){
        return new ResponseEntity<>(testDrivesService.saveTestDriveRequest(id, testDriveRequestDTO), HttpStatus.OK);
    }

    @GetMapping("/requests")
    public ResponseEntity<List<TestDriveResponseDTO>> findAllTestDriveRequests(){
        return new ResponseEntity<>(testDrivesService.findAllTestDriveRequests(), HttpStatus.OK);
    }

    @GetMapping("/requests/{id}")
    public ResponseEntity<TestDriveResponseDTO> findTestDriveRequestById(@PathVariable UUID id){
        return new ResponseEntity<>(testDrivesService.findTestDriveRequestById(id), HttpStatus.OK);
    }

    @DeleteMapping("/requests/{id}")
    public ResponseEntity<Void> deleteTestDriveRequestById(@PathVariable UUID id){
        testDrivesService.deleteTestDriveRequestById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/requests/{id}")
    public ResponseEntity<TestDriveResponseDTO> restoreTestDriveRequestById(@PathVariable UUID id){
        return new ResponseEntity<>(testDrivesService.restoreTestDriveRequestById(id), HttpStatus.OK);
    }

    @PutMapping("/cars/{id}")
    public ResponseEntity<CarResponseDTO> addCarForTestDrive(@PathVariable UUID id){
        return new ResponseEntity<>(testDrivesService.saveCarForTestDrive(id), HttpStatus.OK);
    }

    @DeleteMapping("/cars/{id}")
    public ResponseEntity<Void> deleteCarForTestDriveById(@PathVariable UUID id){
        testDrivesService.deleteCarForTestDriveById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/cars")
    public ResponseEntity<List<CarResponseDTO>> findAllCarsForTestDrives(@ModelAttribute CarFilterRequestDTO carFilterDTO){
        return new ResponseEntity<>(testDrivesService.findAllCarsForTestDrives(carFilterDTO), HttpStatus.OK);
    }

    @GetMapping("/cars/{id}")
    public ResponseEntity<CarResponseDTO> findCarForTestDriveById(@PathVariable UUID id){
        return new ResponseEntity<>(testDrivesService.findCarForTestDriveById(id), HttpStatus.OK);
    }
}