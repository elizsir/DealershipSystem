package ru.elizsir.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.application.dto.request.StockOrderRequestDTO;
import ru.elizsir.application.dto.response.StockOrderResponseDTO;
import ru.elizsir.domain.entities.orders.StockOrder;
import ru.elizsir.domain.entities.orders.orderStates.CreatedOrderState;

import java.util.UUID;

@Component
@AllArgsConstructor
public class StockOrderMapper{
    private final ModelMapper modelMapper;

    public StockOrder toModel(StockOrderRequestDTO orderDTO, UUID clientId, UUID carShopManagerId, UUID id){

        return StockOrder.builder()
                .id(id)
                .carId(orderDTO.getCarId())
                .carShopManagerId(carShopManagerId)
                .clientId(clientId)
                .state(new CreatedOrderState())
                .build();
    }

    public StockOrderResponseDTO toDTO(StockOrder order){
        String state = modelMapper.map(order.getState().getStateName(), String.class);
        String cancellationReason = order.getCancellationReason().isEmpty() ? null : order.getCancellationReason().get();

        return new StockOrderResponseDTO(
                order.getClientId(),
                order.getCarShopManagerId(),
                order.getCarId(),
                order.getId(),
                state,
                order.getCreatedAt().toString(),
                order.getUpdatedAt().toString(),
                cancellationReason,
                order.isDeleted());
    }
}