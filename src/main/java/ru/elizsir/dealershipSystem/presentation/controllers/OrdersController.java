package ru.elizsir.dealershipSystem.presentation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.elizsir.dealershipSystem.application.contracts.OrdersService;
import ru.elizsir.dealershipSystem.application.dto.request.OrderFilterRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.OrderRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.OrderResponseDTO;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/orders")
public class OrdersController {
    private final OrdersService ordersService;

    @PostMapping
    public ResponseEntity<OrderResponseDTO> addOrder(@RequestBody OrderRequestDTO orderDTO){
        return new ResponseEntity<>(ordersService.saveOrder(null, orderDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> updateOrder(@PathVariable UUID id, @RequestBody OrderRequestDTO orderDTO){
        return new ResponseEntity<>(ordersService.saveOrder(id, orderDTO), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> findAllOrders(@ModelAttribute OrderFilterRequestDTO orderFilterDTO){
        return new ResponseEntity<>(ordersService.findAllOrders(orderFilterDTO), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> findOrderById(@PathVariable UUID id){
        return new ResponseEntity<>(ordersService.findOrderById(id), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrderById(@PathVariable UUID id){
        ordersService.deleteOrderById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> restoreOrderById(@PathVariable UUID id){
        return new ResponseEntity<>(ordersService.restoreOrderById(id), HttpStatus.OK);
    }

    @PutMapping("/approve/{id}")
    public ResponseEntity<OrderResponseDTO> approveOrder(@PathVariable UUID id){
        return new ResponseEntity<>(ordersService.approveOrder(id), HttpStatus.OK);
    }

    @PutMapping("/await-payment/{id}")
    public ResponseEntity<OrderResponseDTO> awaitPaymentOrder(@PathVariable UUID id){
        return new ResponseEntity<>(ordersService.awaitPaymentOrder(id), HttpStatus.OK);
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<OrderResponseDTO> cancelOrder(@PathVariable UUID id){
        return new ResponseEntity<>(ordersService.cancelOrder(id), HttpStatus.OK);
    }

    @PutMapping("/complete/{id}")
    public ResponseEntity<OrderResponseDTO> completeOrder(@PathVariable UUID id){
        return new ResponseEntity<>(ordersService.completeOrder(id), HttpStatus.OK);
    }

    @PutMapping("/pay/{id}")
    public ResponseEntity<OrderResponseDTO> payOrder(@PathVariable UUID id){
        return new ResponseEntity<>(ordersService.payOrder(id), HttpStatus.OK);
    }

    @PutMapping("/ready/{id}")
    public ResponseEntity<OrderResponseDTO> readyOrder(@PathVariable UUID id){
        return new ResponseEntity<>(ordersService.readyOrder(id), HttpStatus.OK);
    }
}