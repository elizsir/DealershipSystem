package ru.elizsir.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.application.contracts.services.SparePartsService;
import ru.elizsir.application.dto.request.SparePartRequestDTO;
import ru.elizsir.application.dto.response.SparePartAvailabilityResponseDTO;
import ru.elizsir.application.dto.response.SparePartResponseDTO;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/spare-parts")
public class SparePartsController {
    private final SparePartsService sparePartsService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<SparePartResponseDTO> createSparePart(@RequestBody SparePartRequestDTO sparePartDTO){
        return new ResponseEntity<>(sparePartsService.createSparePart(sparePartDTO), HttpStatus.CREATED);
    }

    @PatchMapping("add/{id}")
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN')")
    public ResponseEntity<SparePartAvailabilityResponseDTO> addSparePart(@PathVariable UUID id){
        return new ResponseEntity<>(sparePartsService.addSparePart(id), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<SparePartResponseDTO> updateSparePart(@PathVariable UUID id, @RequestBody SparePartRequestDTO sparePartDTO){
        return new ResponseEntity<>(sparePartsService.updateSparePart(id, sparePartDTO), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> deleteSparePartById(@PathVariable("id") UUID id){
        sparePartsService.deleteSparePartById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/restore/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<SparePartResponseDTO> restoreSparePartById(@PathVariable("id") UUID id){
        return new ResponseEntity<>(sparePartsService.restoreSparePartById(id), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<SparePartResponseDTO> findSparePartById(@PathVariable("id") UUID id){
        return new ResponseEntity<>(sparePartsService.findSparePartById(id), HttpStatus.OK);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SparePartResponseDTO>> findAllSpareParts(){
        return new ResponseEntity<>(sparePartsService.findAllSpareParts(), HttpStatus.OK);
    }
}
