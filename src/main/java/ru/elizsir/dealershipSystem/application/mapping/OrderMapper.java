package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.application.dto.OrderDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.domain.entities.orders.orderStates.BaseOrderState;
import ru.elizsir.dealershipSystem.domain.enums.OrderTarget;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.time.Instant;
import java.util.UUID;

@AllArgsConstructor
public class OrderMapper{
    private final ModelMapper modelMapper;

    public Order toModel(OrderDTO orderDTO, User client, User carShopManager, Car car, OrderTarget target){
        BaseOrderState state = modelMapper.map(orderDTO.getState(), BaseOrderState.class);
        Instant createdAt = modelMapper.map(orderDTO.getCreatedAt(), Instant.class);
        Instant updatedAt = modelMapper.map(orderDTO.getUpdatedAt(), Instant.class);
        boolean isDeleted = modelMapper.map(orderDTO.isDeleted(), boolean.class);
        UUID id = modelMapper.map(orderDTO.getCarId(), UUID.class);

        return Order.builder()
                .id(id)
                .createdAt(createdAt)
                .isDeleted(isDeleted)
                .car(car)
                .carShopManager(carShopManager)
                .client(client)
                .state(state)
                .target(target)
                .updatedAt(updatedAt)
                .build();
    }

    public OrderDTO toDTO(Order order){
        String state = modelMapper.map(order.getState(), String.class);
        String target = modelMapper.map(order.getTarget(), String.class);

        return new OrderDTO(
                order.getClient().getId(),
                order.getCarShopManager().getId(),
                order.getCar().getId(),
                order.getId(),
                state,
                target,
                order.getCreatedAt().toString(),
                order.isDeleted());
    }
}