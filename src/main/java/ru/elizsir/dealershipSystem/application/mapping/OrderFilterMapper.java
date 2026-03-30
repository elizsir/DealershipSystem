package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.application.contracts.models.OrderFilterParameters;
import ru.elizsir.dealershipSystem.application.dto.request.OrderFilterRequestDTO;
import ru.elizsir.dealershipSystem.domain.enums.*;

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