package ru.elizsir.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.application.dto.request.AssemblyProductionOrderRequestDTO;
import ru.elizsir.application.dto.request.AssemblyStockOrderRequestDTO;
import ru.elizsir.application.dto.response.AssembledOrderResponseDTO;
import ru.elizsir.domain.entities.orders.AssemblyProductionOrder;
import ru.elizsir.domain.entities.orders.AssemblyStockOrder;
import ru.elizsir.domain.entities.orders.BaseAssemblyOrder;
import ru.elizsir.domain.entities.orders.orderStates.CreatedOrderState;
import ru.elizsir.domain.enums.CarColor;

@Component
@AllArgsConstructor
public class AssembledOrderMapper {
    private final ModelMapper modelMapper;

    public AssemblyStockOrder toModel(AssemblyStockOrderRequestDTO orderDTO){
        return AssemblyStockOrder.builder()
                .carId(orderDTO.getCarId())
                .sourceOrderId(orderDTO.getSourceOrderId())
                .state(new CreatedOrderState())
                .build();
    }

    public AssemblyProductionOrder toModel(AssemblyProductionOrderRequestDTO orderDTO){
        CarColor carColor = modelMapper.map(orderDTO.getColor(), CarColor.class);

        return AssemblyProductionOrder.builder()
                .carModelId(orderDTO.getCarModelId())
                .wheelsID(orderDTO.getWheelsId())
                .interiorId(orderDTO.getInteriorId())
                .rudderId(orderDTO.getRudderId())
                .transmissionId(orderDTO.getTransmissionId())
                .color(carColor)
                .sourceOrderId(orderDTO.getSourceOrderId())
                .state(new CreatedOrderState())
                .build();
    }

    public AssembledOrderResponseDTO toDTO(BaseAssemblyOrder order){
        return new AssembledOrderResponseDTO(order.getId(), order.getSourceOrderId(), order.getCarId(),
                order.getStockManagerId(), order.getCreatedAt(), order.getUpdatedAt(), order.isDeleted());
    }
}