package ru.elizsir.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.application.dto.request.ProductionOrderRequestDTO;
import ru.elizsir.application.dto.response.ProductionOrderResponseDTO;
import ru.elizsir.domain.entities.orders.ProductionOrder;
import ru.elizsir.domain.entities.orders.orderStates.CreatedOrderState;
import ru.elizsir.domain.enums.CarColor;

import java.util.UUID;

@Component
@AllArgsConstructor
public class ProductionOrderMapper{
    private final ModelMapper modelMapper;

    public ProductionOrder toModel(ProductionOrderRequestDTO orderDTO, UUID clientId, UUID carShopManagerId, UUID id){

        return ProductionOrder.builder()
                .carModelId(orderDTO.getCarModelId())
                .wheelsId(orderDTO.getWheelsId())
                .rudderId(orderDTO.getRudderId())
                .transmissionId(orderDTO.getTransmissionId())
                .interiorId(orderDTO.getInteriorId())
                .color(modelMapper.map(orderDTO.getColor(), CarColor.class))
                .clientId(clientId)
                .carShopManagerId(carShopManagerId)
                .state(new CreatedOrderState())
                .id(id)
                .build();
    }

    public ProductionOrderResponseDTO toDTO(ProductionOrder order){
        String state = modelMapper.map(order.getState().getStateName(), String.class);
        String cancellationReason = order.getCancellationReason().isEmpty() ? null : order.getCancellationReason().get();

        return new ProductionOrderResponseDTO(
                order.getClientId(),
                order.getCarShopManagerId(),
                order.getCarModelId(),
                order.getWheelsId(),
                order.getTransmissionId(),
                order.getInteriorId(),
                order.getRudderId(),
                order.getColor().name(),
                order.getId(),
                state,
                order.getCreatedAt().toString(),
                order.getUpdatedAt().toString(),
                cancellationReason,
                order.isDeleted());
    }
}