package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.application.dto.request.OrderRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.OrderResponseDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.domain.entities.orders.orderStates.CreatedOrderState;
import ru.elizsir.dealershipSystem.domain.enums.OrderTarget;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.UUID;

@Component
@AllArgsConstructor
public class OrderMapper{
    private final ModelMapper modelMapper;

    public Order toModel(OrderRequestDTO orderDTO, User client, User carShopManager, Car car, OrderTarget target, UUID id){

        return Order.builder()
                .id(id)
                .car(car)
                .carShopManager(carShopManager)
                .client(client)
                .state(new CreatedOrderState())
                .target(target)
                .build();
    }

    public OrderResponseDTO toDTO(Order order){
        String state = modelMapper.map(order.getState().getStateName(), String.class);

        return new OrderResponseDTO(
                order.getClient().getId(),
                order.getCarShopManager().getId(),
                order.getCar().getId(),
                order.getId(),
                state,
                order.getCreatedAt().toString(),
                order.getUpdatedAt().toString(),
                order.isDeleted());
    }
}