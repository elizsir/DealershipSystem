package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.application.dto.OrderDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.domain.entities.orders.orderStates.BaseOrderState;
import ru.elizsir.dealershipSystem.domain.enums.OrderTarget;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.UUID;

@AllArgsConstructor
public class OrderMapper{
    private final ModelMapper modelMapper;

    public Order toModel(OrderDTO orderDTO, User client, User carShopManager, Car car){
        UUID id = orderDTO.getOrderId();
        BaseOrderState state = modelMapper.map(orderDTO.getState(), BaseOrderState.class);
        OrderTarget target = modelMapper.map(orderDTO.getTarget(), OrderTarget.class);

        return new Order(client, carShopManager, car, id, target, state);
    }

    public OrderDTO toDTO(Order order){
        String state = modelMapper.map(order.getState(), String.class);

        return new OrderDTO(
                order.getClient().getId(),
                order.getCarShopManager().getId(),
                order.getCar().getId(),
                order.getId(),
                state,
                order.getTarget().name());
    }
}