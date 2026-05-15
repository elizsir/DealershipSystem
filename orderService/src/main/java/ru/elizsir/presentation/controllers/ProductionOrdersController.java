package ru.elizsir.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.application.contracts.services.ProductionOrdersService;
import ru.elizsir.application.dto.request.ProductionOrderRequestDTO;
import ru.elizsir.application.dto.response.ProductionOrderResponseDTO;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/orders/production")
public class ProductionOrdersController {
    private final ProductionOrdersService ordersService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ProductionOrderResponseDTO> createOrder(@RequestBody ProductionOrderRequestDTO orderDTO, Authentication authentication){
        UUID userId = UUID.fromString(authentication.getName());

        return new ResponseEntity<>(ordersService.createOrder(userId, orderDTO), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ProductionOrderResponseDTO>> findAllOrders(Authentication authentication){
        return new ResponseEntity<>(ordersService.findAllOrders(authentication), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProductionOrderResponseDTO> findOrderById(@PathVariable UUID id, Authentication authentication){
        boolean isUser = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        if (isUser && !ordersService.isOrderOwner(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(ordersService.findOrderById(id), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteOrderById(@PathVariable UUID id){
        ordersService.deleteOrderById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ProductionOrderResponseDTO> restoreOrderById(@PathVariable UUID id){
        return new ResponseEntity<>(ordersService.restoreOrderById(id), HttpStatus.OK);
    }

    @PutMapping("/accept/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ProductionOrderResponseDTO> acceptOrder(@PathVariable UUID id, Authentication authentication){
        UUID managerId = UUID.fromString(authentication.getName());
        return new ResponseEntity<>(ordersService.acceptOrder(managerId, id), HttpStatus.OK);
    }

    @PutMapping("/approve/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProductionOrderResponseDTO> approveOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.canApprove(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(ordersService.approveOrder(id), HttpStatus.OK);
    }

    @PutMapping("/await-payment/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ProductionOrderResponseDTO> awaitPaymentOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.isOrderManager(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }

        return new ResponseEntity<>(ordersService.awaitPaymentOrder(id), HttpStatus.OK);
    }

    @PutMapping("/cancel/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ProductionOrderResponseDTO> cancelOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.isOrderOwner(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(ordersService.cancelOrder(id, "request of the user"), HttpStatus.OK);
    }

    @PutMapping("/complete/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ProductionOrderResponseDTO> completeOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.isOrderManager(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(ordersService.completeOrder(id), HttpStatus.OK);
    }

    @PutMapping("/pay/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ProductionOrderResponseDTO> payOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.isOrderOwner(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(ordersService.payOrder(id), HttpStatus.OK);
    }
}