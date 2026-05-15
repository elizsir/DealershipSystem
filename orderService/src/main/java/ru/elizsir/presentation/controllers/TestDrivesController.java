package ru.elizsir.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.application.contracts.services.TestDrivesService;
import ru.elizsir.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.application.dto.response.TestDriveResponseDTO;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/test-drives")
public class TestDrivesController {
    private final TestDrivesService testDrivesService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<TestDriveResponseDTO> createTestDriveRequest(@RequestBody TestDriveRequestDTO testDriveRequestDTO, Authentication authentication){
        UUID userId = UUID.fromString(authentication.getName());
        return new ResponseEntity<>(testDrivesService.createTestDriveRequest(userId, testDriveRequestDTO), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TestDriveResponseDTO>> findAllTestDriveRequests(Authentication authentication){
        return new ResponseEntity<>(testDrivesService.findAllTestDriveRequests(authentication), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TestDriveResponseDTO> findTestDriveRequestById(@PathVariable UUID id, Authentication authentication){
        boolean isUser = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        if (isUser && !testDrivesService.isTestDriveOwner(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }

        return new ResponseEntity<>(testDrivesService.findTestDriveRequestById(id), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteTestDriveRequestById(@PathVariable UUID id){
        testDrivesService.deleteTestDriveRequestById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<TestDriveResponseDTO> restoreTestDriveRequestById(@PathVariable UUID id){
        return new ResponseEntity<>(testDrivesService.restoreTestDriveRequestById(id), HttpStatus.OK);
    }

    @PutMapping("/approve/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<TestDriveResponseDTO> approveTestDrive(@PathVariable UUID id, Authentication authentication){
        return new ResponseEntity<>(testDrivesService.approveTestDriveRequest(id), HttpStatus.OK);
    }

    @PutMapping("/cancel/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<TestDriveResponseDTO> cancelTestDrive(@PathVariable UUID id, Authentication authentication){
        if (!testDrivesService.isTestDriveOwner(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(testDrivesService.cancelTestDriveRequest(id, "request of the user"), HttpStatus.OK);
    }
}