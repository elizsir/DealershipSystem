package ru.elizsir.dealershipSystem.orderService.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.orderService.application.contracts.models.OrderFilterParameters;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.OrderFilterRequestDTO;
import ru.elizsir.dealershipSystem.orderService.domain.enums.OrderTarget;

import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class OrderFilterMapper {
    private final ModelMapper modelMapper;

    public OrderFilterParameters toModel(OrderFilterRequestDTO orderFilterDTO){
        List<OrderTarget> targets = orderFilterDTO.getTargets() != null ?  orderFilterDTO.getTargets().stream().map(target -> modelMapper.map(target, OrderTarget.class)).collect(Collectors.toList()) : null;
        return new OrderFilterParameters(targets);
    }
}