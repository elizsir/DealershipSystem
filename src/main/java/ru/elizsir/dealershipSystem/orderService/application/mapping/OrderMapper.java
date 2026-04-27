package ru.elizsir.dealershipSystem.orderService.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.OrderRequestDTO;
import ru.elizsir.dealershipSystem.orderService.application.dto.response.OrderResponseDTO;
import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates.CreatedOrderState;
import ru.elizsir.dealershipSystem.orderService.domain.enums.OrderTarget;

import java.util.UUID;

@Component
@AllArgsConstructor
public class OrderMapper{
    private final ModelMapper modelMapper;

    public Order toModel(OrderRequestDTO orderDTO, UUID clientId, UUID carShopManagerId, UUID carId, OrderTarget target, UUID id){

        return Order.builder()
                .id(id)
                .carId(carId)
                .carShopManagerId(carShopManagerId)
                .clientId(clientId)
                .state(new CreatedOrderState())
                .target(target)
                .build();
    }

    public OrderResponseDTO toDTO(Order order){
        String state = modelMapper.map(order.getState().getStateName(), String.class);

        return new OrderResponseDTO(
                order.getClientId(),
                order.getCarShopManagerId(),
                order.getCarId(),
                order.getId(),
                state,
                order.getCreatedAt().toString(),
                order.getUpdatedAt().toString(),
                order.getTarget().name(),
                order.isDeleted());
    }
}