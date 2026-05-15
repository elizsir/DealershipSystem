package ru.elizsir.application.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.elizsir.application.contracts.services.AssemblyOrdersService;
import ru.elizsir.application.contracts.services.CarsService;
import ru.elizsir.application.dto.request.AssemblyProductionOrderRequestDTO;
import ru.elizsir.application.dto.request.AssemblyStockOrderRequestDTO;
import ru.elizsir.application.dto.request.CarRequestDTO;
import ru.elizsir.application.dto.response.AssembledOrderResponseDTO;
import ru.elizsir.application.dto.response.CarResponseDTO;
import ru.elizsir.application.mapping.AssembledOrderMapper;
import ru.elizsir.converters.UUIDConverter;
import ru.elizsir.domain.entities.cars.Car;
import ru.elizsir.domain.entities.cars.CarModel;
import ru.elizsir.domain.entities.orders.AssemblyProductionOrder;
import ru.elizsir.domain.entities.orders.AssemblyStockOrder;
import ru.elizsir.domain.entities.orders.orderStates.AssembledOrderState;
import ru.elizsir.domain.entities.orders.orderStates.CreatedOrderState;
import ru.elizsir.domain.entities.spareParts.SparePartAvailability;
import ru.elizsir.domain.enums.CarTarget;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.domain.storages.*;
import ru.elizsir.events.OutboxEvent;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.messages.response.FailureOrderOperationMessage;
import ru.elizsir.messages.response.SuccessOrderOperationMessage;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssemblyOrdersServiceImpl implements AssemblyOrdersService {
    private final CarsStorage carsStorage;
    private final CarModelsStorage carModelsStorage;
    private final AssemblyProductionOrderStorage assemblyProductionOrderStorage;
    private final AssemblyStockOrderStorage assemblyStockOrderStorage;
    private final AssembledOrderMapper assembledOrderMapper;
    private final SparePartsAvailabilityStorage sparePartsAvailabilityStorage;
    private final CarsService carsService;
    private final OutboxEventsStorage outboxEventsStorage;
    private final ObjectMapper objectMapper;

    @Override
    public boolean isOrderManager(UUID orderId, Authentication authentication){
        UUID managerId = UUID.fromString(authentication.getName());
        if (assemblyProductionOrderStorage.findByIdAndIsDeletedFalse(orderId).isEmpty()){
            if (assemblyStockOrderStorage.findById(orderId).isEmpty()){
                throw new SearchException("Order not found");
            }

            return assemblyStockOrderStorage.findByIdAndIsDeletedFalse(orderId).get().getStockManagerId().equals(managerId);
        }
        return assemblyProductionOrderStorage.findByIdAndIsDeletedFalse(orderId).get().getStockManagerId().equals(managerId);
    }

    @Transactional
    private void reserveSparePart(UUID sparePartId, UUID orderId, UUID traceId){

        try{
            SparePartAvailability sparePartAvailability = sparePartsAvailabilityStorage.findById(sparePartId).get();
            sparePartAvailability.deleteSparePart();
            sparePartsAvailabilityStorage.save(sparePartAvailability);
        } catch(Exception e){
            FailureOrderOperationMessage message = FailureOrderOperationMessage.builder()
                    .orderId(orderId)
                    .comment("spare part is not available")
                    .orderType("production")
                    .traceId(traceId)
                    .build();

            try {
                outboxEventsStorage.save(OutboxEvent.builder()
                        .json(objectMapper.writeValueAsString(message))
                        .eventType("cancel order")
                        .traceId(message.getTraceId())
                        .build());
            } catch (JsonProcessingException ex) {
                log.error("Failed to serialize message", ex);
                throw new ConversionException();
            }
            log.info("Cancel event saved to outbox for orderId={}", orderId);
        }
    }

    @Override
    @Transactional
    public void createAssemblyProductionOrder(AssemblyProductionOrderRequestDTO assemblyProductionOrderRequestDTO) {

        if (carModelsStorage.findByIdAndIsDeletedFalse(assemblyProductionOrderRequestDTO.getCarModelId()).isEmpty()){

            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage.builder()
                    .orderId(assemblyProductionOrderRequestDTO.getSourceOrderId())
                    .comment("car model not found")
                    .orderType("production")
                    .traceId(traceId)
                    .build();

            try {
                log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .json(objectMapper.writeValueAsString(message))
                        .eventType("cancel order")
                        .traceId(traceId)
                        .build());

                log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
            } catch (JsonProcessingException e) {

                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);
                throw new ConversionException();
            }
        }

        CarModel carModel = carModelsStorage.findByIdAndIsDeletedFalse(assemblyProductionOrderRequestDTO.getCarModelId()).get();

        String traceIdStr = MDC.get("traceId");
        UUID traceId = UUIDConverter.fromString(traceIdStr);

        if (assemblyProductionOrderRequestDTO.getInteriorId() != null) {
            reserveSparePart(assemblyProductionOrderRequestDTO.getInteriorId(),
                    assemblyProductionOrderRequestDTO.getSourceOrderId(), traceId);
        }

        if (assemblyProductionOrderRequestDTO.getWheelsId() != null) {
            reserveSparePart(assemblyProductionOrderRequestDTO.getWheelsId(),
                    assemblyProductionOrderRequestDTO.getSourceOrderId(), traceId);
        }

        if (assemblyProductionOrderRequestDTO.getTransmissionId() != null) {
            reserveSparePart(assemblyProductionOrderRequestDTO.getTransmissionId(),
                    assemblyProductionOrderRequestDTO.getSourceOrderId(), traceId);
        }

        if (assemblyProductionOrderRequestDTO.getRudderId() != null) {
            reserveSparePart(assemblyProductionOrderRequestDTO.getRudderId(),
                    assemblyProductionOrderRequestDTO.getSourceOrderId(), traceId);
        }

        AssemblyProductionOrder order = assembledOrderMapper.toModel(assemblyProductionOrderRequestDTO);

        assemblyProductionOrderStorage.save(order);
    }

    @Override
    @Transactional
    public void createAssemblyStockOrder(AssemblyStockOrderRequestDTO assemblyStockOrderRequestDTO) {
        if (carsStorage.findByIdAndIsDeletedFalse(assemblyStockOrderRequestDTO.getCarId()).isEmpty()){

            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage
                    .builder()
                    .orderId(assemblyStockOrderRequestDTO.getSourceOrderId())
                    .comment("Car not found")
                    .orderType("stock")
                    .traceId(traceId)
                    .build();

            try {
                log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .json(objectMapper.writeValueAsString(message))
                        .eventType("cancel order")
                        .traceId(traceId)
                        .build());

                log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

                throw new ConversionException();
            }
        }

        Car car = carsStorage.findByIdAndIsDeletedFalse(assemblyStockOrderRequestDTO.getCarId()).get();

        if (car.getTarget() != CarTarget.FREE){

            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage
                    .builder()
                    .orderId(assemblyStockOrderRequestDTO.getSourceOrderId())
                    .comment("Car is not for order")
                    .orderType("stock")
                    .traceId(traceId)
                    .build();

            try {
                log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .json(objectMapper.writeValueAsString(message))
                        .eventType("cancel order")
                        .traceId(traceId)
                        .build());

                log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

                throw new ConversionException();
            }
        }

        carsStorage.save(Car.builder()
                .cost(car.getCost())
                .createdAt(car.getCreatedAt())
                .color(car.getColor())
                .carModel(car.getCarModel())
                .id(car.getId())
                .interior(car.getInterior())
                .isDeleted(car.isDeleted())
                .rudder(car.getRudder())
                .target(CarTarget.ORDER)
                .transmission(car.getTransmission())
                .updatedAt(Instant.now())
                .wheels(car.getWheels())
                .build());

        assemblyStockOrderStorage.save(AssemblyStockOrder.builder()
                .state(new CreatedOrderState())
                .carId(assemblyStockOrderRequestDTO.getCarId())
                .sourceOrderId(assemblyStockOrderRequestDTO.getSourceOrderId())
                .build());
    }

    @Override
    @Transactional
    public AssembledOrderResponseDTO acceptStockOrder(UUID warehouseAdminId, UUID assemblyStockOrderId) {
        if (assemblyStockOrderStorage.findByIdAndIsDeletedFalse(assemblyStockOrderId).isEmpty()){

            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage
                    .builder()
                    .orderId(assemblyStockOrderId)
                    .comment("Order not found")
                    .orderType("stock")
                    .traceId(traceId)
                    .build();

            try {
                log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .eventType("cancel order")
                        .json(objectMapper.writeValueAsString(message))
                        .traceId(traceId)
                        .build());

                log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

                throw new ConversionException();
            }
        }

        AssemblyStockOrder assemblyStockOrder = assemblyStockOrderStorage.findByIdAndIsDeletedFalse(assemblyStockOrderId).get();

        assemblyStockOrder = AssemblyStockOrder.builder()
                .carId(assemblyStockOrder.getCarId())
                .sourceOrderId(assemblyStockOrder.getSourceOrderId())
                .state(assemblyStockOrder.getState())
                .stockManagerId(warehouseAdminId)
                .id(assemblyStockOrderId)
                .createdAt(assemblyStockOrder.getCreatedAt())
                .updatedAt(Instant.now())
                .isDeleted(assemblyStockOrder.isDeleted())
                .build();

        return assembledOrderMapper.toDTO(assemblyStockOrderStorage.save(assemblyStockOrder));
    }

    @Override
    @Transactional
    public AssembledOrderResponseDTO acceptProductionOrder(UUID warehouseAdminId, UUID assemblyProductionOrderId) {
        if (assemblyProductionOrderStorage.findByIdAndIsDeletedFalse(assemblyProductionOrderId).isEmpty()){

            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage
                    .builder()
                    .orderId(assemblyProductionOrderId)
                    .comment("Order not found")
                    .orderType("production")
                    .traceId(traceId)
                    .build();

            try {
                log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .eventType("cancel order")
                        .json(objectMapper.writeValueAsString(message))
                        .traceId(traceId)
                        .build());

                log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

                throw new ConversionException();
            }
        }

        AssemblyProductionOrder assemblyProductionOrder = assemblyProductionOrderStorage.findByIdAndIsDeletedFalse(assemblyProductionOrderId).get();

        assemblyProductionOrder = AssemblyProductionOrder.builder()
                .carModelId(assemblyProductionOrder.getCarModelId())
                .wheelsID(assemblyProductionOrder.getWheelsID())
                .transmissionId(assemblyProductionOrder.getTransmissionId())
                .rudderId(assemblyProductionOrder.getRudderId())
                .interiorId(assemblyProductionOrder.getInteriorId())
                .color(assemblyProductionOrder.getColor())
                .sourceOrderId(assemblyProductionOrder.getSourceOrderId())
                .state(assemblyProductionOrder.getState())
                .stockManagerId(warehouseAdminId)
                .id(assemblyProductionOrderId)
                .createdAt(assemblyProductionOrder.getCreatedAt())
                .updatedAt(Instant.now())
                .isDeleted(assemblyProductionOrder.isDeleted())
                .build();

        return assembledOrderMapper.toDTO(assemblyProductionOrderStorage.save(assemblyProductionOrder));
    }

    @Override
    @Transactional
    public AssembledOrderResponseDTO assemblingStockOrder(UUID assemblyStockOrderId) {
        if (assemblyStockOrderStorage.findByIdAndIsDeletedFalse(assemblyStockOrderId).isEmpty()){
            throw new SearchException("Assembly stock order not found");
        }

        AssemblyStockOrder assemblyStockOrder = assemblyStockOrderStorage.findByIdAndIsDeletedFalse(assemblyStockOrderId).get();

        assemblyStockOrder.getState().assemble(assemblyStockOrder);

        assemblyStockOrderStorage.save(assemblyStockOrder);

        String traceIdStr = MDC.get("traceId");
        UUID traceId = UUIDConverter.fromString(traceIdStr);

        SuccessOrderOperationMessage message = SuccessOrderOperationMessage.builder()
                .orderId(assemblyStockOrder.getSourceOrderId())
                .orderType("stock")
                .traceId(traceId)
                .build();

        try {
            log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

            outboxEventsStorage.save(OutboxEvent.builder()
                    .json(objectMapper.writeValueAsString(message))
                    .eventType("ready")
                    .traceId(traceId)
                    .build());

            log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

            throw new ConversionException();
        }

        return assembledOrderMapper.toDTO(assemblyStockOrder);
    }

    @Override
    public AssembledOrderResponseDTO assemblingProductionOrder(UUID assemblyProductionOrderId) {
        if (assemblyProductionOrderStorage.findByIdAndIsDeletedFalse(assemblyProductionOrderId).isEmpty()){
            throw new SearchException("Assembly production order is not found");
        }

        AssemblyProductionOrder assemblyProductionOrder = assemblyProductionOrderStorage.findByIdAndIsDeletedFalse(assemblyProductionOrderId).get();

        CarResponseDTO carResponseDTO = carsService.createCar(new CarRequestDTO(assemblyProductionOrder.getCarModelId(),
                "order", assemblyProductionOrder.getColor().toString(), assemblyProductionOrder.getWheelsID(),
                assemblyProductionOrder.getTransmissionId(), assemblyProductionOrder.getRudderId(),
                assemblyProductionOrder.getInteriorId()));

        assemblyProductionOrder = AssemblyProductionOrder.builder()
                .carId(carResponseDTO.getCarId())
                .carModelId(carResponseDTO.getCarModelId())
                .sourceOrderId(assemblyProductionOrder.getSourceOrderId())
                .color(assemblyProductionOrder.getColor())
                .createdAt(assemblyProductionOrder.getCreatedAt())
                .id(assemblyProductionOrderId)
                .isDeleted(assemblyProductionOrder.isDeleted())
                .state(new AssembledOrderState())
                .stockManagerId(assemblyProductionOrder.getStockManagerId())
                .updatedAt(Instant.now())
                .interiorId(assemblyProductionOrder.getInteriorId())
                .rudderId(assemblyProductionOrder.getRudderId())
                .transmissionId(assemblyProductionOrder.getWheelsID())
                .wheelsID(assemblyProductionOrder.getWheelsID())
                .build();

        assemblyProductionOrderStorage.save(assemblyProductionOrder);

        String traceIdStr = MDC.get("traceId");
        UUID traceId = UUIDConverter.fromString(traceIdStr);

        SuccessOrderOperationMessage message = SuccessOrderOperationMessage.builder()
                .orderId(assemblyProductionOrder.getSourceOrderId())
                .orderType("production")
                .traceId(traceId)
                .build();

        try {
            log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

            outboxEventsStorage.save(OutboxEvent.builder()
                    .json(objectMapper.writeValueAsString(message))
                    .eventType("ready")
                    .traceId(traceId)
                    .build());

            log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

            throw new ConversionException();
        }

        return assembledOrderMapper.toDTO(assemblyProductionOrder);
    }

    @Transactional
    @Override
    public void deleteStockAssemblyOrderById(UUID id){
        if (assemblyStockOrderStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        AssemblyStockOrder order = assemblyStockOrderStorage.findById(id).get();
        order.setDeleted(true);

        assemblyStockOrderStorage.save(order);
    }

    @Transactional
    @Override
    public void deleteProductionAssemblyOrderById(UUID id){
        if (assemblyProductionOrderStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        AssemblyProductionOrder order = assemblyProductionOrderStorage.findById(id).get();
        order.setDeleted(true);

        assemblyProductionOrderStorage.save(order);
    }

    @Transactional
    @Override
    public AssembledOrderResponseDTO restoreStockAssemblyOrderById(UUID id){
        if (assemblyStockOrderStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        AssemblyStockOrder order = assemblyStockOrderStorage.findById(id).get();
        order.setDeleted(false);

        assemblyStockOrderStorage.save(order);

        return assembledOrderMapper.toDTO(assemblyStockOrderStorage.findById(id).get());
    }

    @Transactional
    @Override
    public AssembledOrderResponseDTO restoreProductionAssemblyOrderById(UUID id){
        if (assemblyProductionOrderStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        AssemblyProductionOrder order = assemblyProductionOrderStorage.findById(id).get();
        order.setDeleted(false);

        assemblyProductionOrderStorage.save(order);

        return assembledOrderMapper.toDTO(assemblyProductionOrderStorage.findById(id).get());
    }
}
