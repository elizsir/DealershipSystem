package ru.elizsir.dealershipSystem.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.dealershipSystem.application.contracts.TestDrivesService;
import ru.elizsir.dealershipSystem.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.OrderFilterRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.OrderResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.TestDriveResponseDTO;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/test-drives")
public class TestDrivesController {
    private final TestDrivesService testDrivesService;

    @PostMapping("/requests")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<TestDriveResponseDTO> addTestDriveRequest(@RequestBody TestDriveRequestDTO testDriveRequestDTO, Authentication authentication){
        UUID userId = UUID.fromString(authentication.getName());
        return new ResponseEntity<>(testDrivesService.createTestDriveRequest(userId, testDriveRequestDTO), HttpStatus.CREATED);
    }

    @PutMapping("/requests/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<TestDriveResponseDTO> updateTestDriveRequest(@PathVariable UUID id, @RequestBody TestDriveRequestDTO testDriveRequestDTO){
        return new ResponseEntity<>(testDrivesService.updateTestDriveRequest(id, testDriveRequestDTO), HttpStatus.OK);
    }

    @GetMapping("/requests")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TestDriveResponseDTO>> findAllTestDriveRequests(Authentication authentication){
        return new ResponseEntity<>(testDrivesService.findAllTestDriveRequests(authentication), HttpStatus.OK);
    }

    @GetMapping("/requests/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TestDriveResponseDTO> findTestDriveRequestById(@PathVariable UUID id, Authentication authentication){
        boolean isUser = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        if (isUser && !testDrivesService.isTestDriveOwner(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }

        return new ResponseEntity<>(testDrivesService.findTestDriveRequestById(id), HttpStatus.OK);
    }

    @DeleteMapping("/requests/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteTestDriveRequestById(@PathVariable UUID id){
        testDrivesService.deleteTestDriveRequestById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/requests/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<TestDriveResponseDTO> restoreTestDriveRequestById(@PathVariable UUID id){
        return new ResponseEntity<>(testDrivesService.restoreTestDriveRequestById(id), HttpStatus.OK);
    }

    @PutMapping("/cars/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'MANAGER')")
    public ResponseEntity<CarResponseDTO> addCarForTestDrive(@PathVariable UUID id){
        return new ResponseEntity<>(testDrivesService.addCarForTestDrive(id), HttpStatus.OK);
    }

    @DeleteMapping("/cars/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deleteCarForTestDriveById(@PathVariable UUID id){
        testDrivesService.deleteCarForTestDriveById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/cars")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CarResponseDTO>> findAllCarsForTestDrives(@ModelAttribute CarFilterRequestDTO carFilterDTO){
        return new ResponseEntity<>(testDrivesService.findAllCarsForTestDrives(carFilterDTO), HttpStatus.OK);
    }

    @GetMapping("/cars/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CarResponseDTO> findCarForTestDriveById(@PathVariable UUID id){
        return new ResponseEntity<>(testDrivesService.findCarForTestDriveById(id), HttpStatus.OK);
    }
}