package ru.elizsir.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.application.contracts.services.AssemblyOrdersService;
import ru.elizsir.application.dto.response.AssembledOrderResponseDTO;

import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/assembly-orders")
public class AssemblyOrdersController {
    private final AssemblyOrdersService assemblyOrdersService;

    @PutMapping("/stock/accept/{id}")
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN')")
    public ResponseEntity<AssembledOrderResponseDTO> acceptStockAssemblyOrder(@PathVariable UUID id, Authentication authentication){
        UUID adminId = UUID.fromString(authentication.getName());
        return new ResponseEntity<>(assemblyOrdersService.acceptStockOrder(adminId, id), HttpStatus.OK);
    }

    @PutMapping("/production/accept/{id}")
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN')")
    public ResponseEntity<AssembledOrderResponseDTO> acceptProductionAssemblyOrder(@PathVariable UUID id, Authentication authentication){
        UUID adminId = UUID.fromString(authentication.getName());
        return new ResponseEntity<>(assemblyOrdersService.acceptProductionOrder(adminId, id), HttpStatus.OK);
    }

    @PutMapping("/stock/assembling/{id}")
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN')")
    public ResponseEntity<AssembledOrderResponseDTO> assemblingStockAssemblyOrder(@PathVariable UUID id, Authentication authentication){
        if (!assemblyOrdersService.isOrderManager(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }

        return new ResponseEntity<>(assemblyOrdersService.assemblingStockOrder(id), HttpStatus.OK);
    }

    @PutMapping("/production/assembling/{id}")
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN')")
    public ResponseEntity<AssembledOrderResponseDTO> assemblingProductionAssemblyOrder(@PathVariable UUID id, Authentication authentication){
        if (!assemblyOrdersService.isOrderManager(id, authentication)) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }

        return new ResponseEntity<>(assemblyOrdersService.assemblingProductionOrder(id), HttpStatus.OK);
    }

    @DeleteMapping("/stock/delete/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteStockAssemblyOrder(@PathVariable UUID id){
        assemblyOrdersService.deleteStockAssemblyOrderById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/production/delete/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteProductionAssemblyOrder(@PathVariable UUID id){
        assemblyOrdersService.deleteProductionAssemblyOrderById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("stock/restore/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<AssembledOrderResponseDTO> restoreStockAssemblyOrder(@PathVariable UUID id){
        return new ResponseEntity<>(assemblyOrdersService.restoreStockAssemblyOrderById(id), HttpStatus.OK);
    }

    @PatchMapping("production/restore/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<AssembledOrderResponseDTO> restoreProductionAssemblyOrder(@PathVariable UUID id){
        return new ResponseEntity<>(assemblyOrdersService.restoreProductionAssemblyOrderById(id), HttpStatus.OK);
    }
}
