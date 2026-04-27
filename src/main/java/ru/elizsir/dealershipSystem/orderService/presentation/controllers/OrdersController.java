package ru.elizsir.dealershipSystem.orderService.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.dealershipSystem.orderService.application.contracts.OrdersService;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.OrderFilterRequestDTO;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.OrderRequestDTO;
import ru.elizsir.dealershipSystem.orderService.application.dto.response.OrderResponseDTO;

import java.util.List;
import java.util.UUID;

// добавить создать заказ с конфиграцией

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/orders")
public class OrdersController {
    private final OrdersService ordersService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OrderResponseDTO> addOrder(@RequestBody OrderRequestDTO orderDTO, Authentication authentication){
        UUID userId = UUID.fromString(authentication.getName());
        System.out.println("Roles: " + authentication.getAuthorities());

        return new ResponseEntity<>(ordersService.createOrder(userId, orderDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<OrderResponseDTO> updateOrder(@PathVariable UUID id, @RequestBody OrderRequestDTO orderDTO){
        return new ResponseEntity<>(ordersService.updateOrder(id, orderDTO), HttpStatus.OK);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OrderResponseDTO>> findAllOrders(@ModelAttribute OrderFilterRequestDTO orderFilterDTO, Authentication authentication){
        return new ResponseEntity<>(ordersService.findAllOrders(orderFilterDTO, authentication), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderResponseDTO> findOrderById(@PathVariable UUID id, Authentication authentication){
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
    public ResponseEntity<OrderResponseDTO> restoreOrderById(@PathVariable UUID id){
        return new ResponseEntity<>(ordersService.restoreOrderById(id), HttpStatus.OK);
    }

    @PutMapping("/accept/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<OrderResponseDTO> acceptOrder(@PathVariable UUID id, Authentication authentication){
        UUID managerId = UUID.fromString(authentication.getName());
        return new ResponseEntity<>(ordersService.acceptOrder(managerId, id), HttpStatus.OK);
    }

    @PutMapping("/approve/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderResponseDTO> approveOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.canApprove(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(ordersService.approveOrder(id), HttpStatus.OK);
    }

    @PutMapping("/await-payment/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<OrderResponseDTO> awaitPaymentOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.isOrderManager(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }

        return new ResponseEntity<>(ordersService.awaitPaymentOrder(id), HttpStatus.OK);
    }

    @PutMapping("/cancel/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OrderResponseDTO> cancelOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.isOrderOwner(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(ordersService.cancelOrder(id), HttpStatus.OK);
    }

    @PutMapping("/complete/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<OrderResponseDTO> completeOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.isOrderManager(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(ordersService.completeOrder(id), HttpStatus.OK);
    }

    @PutMapping("/pay/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OrderResponseDTO> payOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.isOrderOwner(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(ordersService.payOrder(id), HttpStatus.OK);
    }

    @PutMapping("/ready/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<OrderResponseDTO> readyOrder(@PathVariable UUID id, Authentication authentication){
        if (!ordersService.isOrderManager(id, authentication)){
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(ordersService.readyOrder(id), HttpStatus.OK);
    }
}