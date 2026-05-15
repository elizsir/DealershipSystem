package ru.elizsir.application.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.elizsir.application.contracts.services.SparePartsService;
import ru.elizsir.application.dto.request.CheckSparePartsRequestDTO;
import ru.elizsir.application.dto.request.SparePartRequestDTO;
import ru.elizsir.application.dto.response.SparePartAvailabilityResponseDTO;
import ru.elizsir.application.dto.response.SparePartResponseDTO;
import ru.elizsir.application.mapping.SparePartMapper;
import ru.elizsir.converters.UUIDConverter;
import ru.elizsir.domain.entities.cars.Car;
import ru.elizsir.domain.entities.cars.CarBuilder;
import ru.elizsir.domain.entities.cars.CarModel;
import ru.elizsir.domain.entities.spareParts.SparePartAvailability;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;
import ru.elizsir.domain.enums.CarColor;
import ru.elizsir.domain.enums.CarTarget;
import ru.elizsir.domain.enums.SparePartCategory;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.domain.storages.CarModelsStorage;
import ru.elizsir.domain.storages.OutboxEventsStorage;
import ru.elizsir.domain.storages.SparePartsAvailabilityStorage;
import ru.elizsir.domain.storages.SparePartsInfoStorage;
import ru.elizsir.events.OutboxEvent;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.messages.response.FailureOrderOperationMessage;

import java.util.*;

@Service
@Slf4j
@AllArgsConstructor
public class SparePartsServiceImpl implements SparePartsService {
    private final SparePartsInfoStorage sparePartsInfoStorage;
    private final CarModelsStorage carModelsStorage;
    private final SparePartMapper sparePartMapper;
    private final SparePartsAvailabilityStorage sparePartsAvailabilityStorage;
    private final OutboxEventsStorage outboxEventsStorage;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public SparePartResponseDTO createSparePart(SparePartRequestDTO sparePartDTO){
        Set<UUID> uuidCompatibleModels = sparePartDTO.getCompatibleModels();
        Set<CarModel> compatibleModels = new HashSet<CarModel>();

        for (UUID modelId : uuidCompatibleModels){
            Optional<CarModel> carModel = carModelsStorage.findByIdAndIsDeletedFalse(modelId);

            if (carModel.isEmpty()){
                throw new SearchException("Car Model not found");
            }

            compatibleModels.add(carModel.get());
        }

        SparePartInfo sparePartInfo = sparePartMapper.toModel(sparePartDTO, compatibleModels, null);

        SparePartInfo result = sparePartsInfoStorage.save(sparePartInfo);
        sparePartsAvailabilityStorage.save(SparePartAvailability.builder()
                .sparePart(result)
                .available(0)
                .build());

        return sparePartMapper.toDTO(sparePartsInfoStorage.findByIdAndIsDeletedFalse(result.getId()).get());
    }

    @Override
    @Transactional
    public SparePartAvailabilityResponseDTO addSparePart(UUID sparePartInfoId){
        if (sparePartsInfoStorage.findByIdAndIsDeletedFalse(sparePartInfoId).isEmpty()){
            throw new SearchException("Spare part not found");
        }

        SparePartAvailability availability = sparePartsAvailabilityStorage.findById(sparePartInfoId).get();
        availability.addSparePart();
        
        sparePartsAvailabilityStorage.save(availability);
        
        return new SparePartAvailabilityResponseDTO(availability.getSparePart().getId(), availability.getAvailable());
    }

    @Override
    @Transactional
    public SparePartResponseDTO updateSparePart(UUID id, SparePartRequestDTO sparePartDTO){
        Set<UUID> uuidCompatibleModels = sparePartDTO.getCompatibleModels();
        Set<CarModel> compatibleModels = new HashSet<CarModel>();

        for (UUID modelId : uuidCompatibleModels){
            Optional<CarModel> carModel = carModelsStorage.findByIdAndIsDeletedFalse(modelId);

            if (carModel.isEmpty()){
                throw new SearchException("Car Model not found");
            }

            compatibleModels.add(carModel.get());
        }

        SparePartInfo sparePartInfo = sparePartMapper.toModel(sparePartDTO, compatibleModels, id);;

        if (sparePartsInfoStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Spare part not found");
        } else{
            sparePartInfo = SparePartInfo.builder()
                    .cost(sparePartInfo.getCost())
                    .model(sparePartInfo.getModel())
                    .category(sparePartInfo.getCategory())
                    .createdAt(sparePartsInfoStorage.findByIdAndIsDeletedFalse(id).get().getCreatedAt())
                    .id(sparePartInfo.getId())
                    .isDeleted(sparePartsInfoStorage.findByIdAndIsDeletedFalse(id).get().isDeleted())
                    .compatibleModels(sparePartInfo.getCompatibleModels())
                    .build();
        }

        SparePartInfo result = sparePartsInfoStorage.save(sparePartInfo);

        return sparePartMapper.toDTO(sparePartsInfoStorage.findByIdAndIsDeletedFalse(result.getId()).get());
    }

    @Override
    @Transactional
    public void deleteSparePartById(UUID id){

        if (sparePartsInfoStorage.findById(id).isEmpty()){
            throw new SearchException("Spare part not found");
        }

        SparePartInfo sparePartInfo = sparePartsInfoStorage.findById(id).get();
        sparePartInfo.setDeleted(true);

        sparePartsInfoStorage.save(sparePartInfo);
    }

    @Override
    @Transactional
    public SparePartResponseDTO restoreSparePartById(UUID id){

        if (sparePartsInfoStorage.findById(id).isEmpty()){
            throw new SearchException("Spare part not found");
        }

        SparePartInfo sparePartInfo = sparePartsInfoStorage.findById(id).get();
        sparePartInfo.setDeleted(false);

        return sparePartMapper.toDTO(sparePartsInfoStorage.save(sparePartInfo));
    }

    @Override
    public SparePartResponseDTO findSparePartById(UUID id){

        if (sparePartsInfoStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Spare part not found");
        }

        return sparePartMapper.toDTO(sparePartsInfoStorage.findByIdAndIsDeletedFalse(id).get());
    }

    @Override
    public List<SparePartResponseDTO> findAllSpareParts(){
        return sparePartsInfoStorage.findAll().stream().map(sparePartMapper::toDTO).toList();
    }



    @Override
    public void checkSpareParts(CheckSparePartsRequestDTO checkSparePartsRequestDTO) {
        if (carModelsStorage.findByIdAndIsDeletedFalse(checkSparePartsRequestDTO.getCarModelId()).isEmpty()){

            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage.builder()
                    .orderId(checkSparePartsRequestDTO.getOrderId())
                    .comment("car model not found")
                    .orderType("production")
                    .traceId(traceId)
                    .build();

            try {
                log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .eventType("cancel order")
                        .traceId(traceId)
                        .json(objectMapper.writeValueAsString(message))
                        .build());

                log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

                throw new ConversionException();
            }
        }

        CarModel carModel = carModelsStorage.findByIdAndIsDeletedFalse(checkSparePartsRequestDTO.getCarModelId()).get();

        SparePartInfo interior = null;
        SparePartInfo rudder = null;
        SparePartInfo transmission = null;
        SparePartInfo wheels = null;

        if (checkSparePartsRequestDTO.getInteriorId() != null) {
            if (sparePartsInfoStorage.findByIdAndIsDeletedFalse(checkSparePartsRequestDTO.getInteriorId()).isEmpty()
                    || sparePartsInfoStorage.findByIdAndIsDeletedFalse
                        (checkSparePartsRequestDTO.getInteriorId()).get().getCategory() != SparePartCategory.INTERIOR){

                String traceIdStr = MDC.get("traceId");
                UUID traceId = UUIDConverter.fromString(traceIdStr);;

                FailureOrderOperationMessage message = FailureOrderOperationMessage.builder()
                        .orderId(checkSparePartsRequestDTO.getOrderId())
                        .comment("interior not found")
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
                return;
            }
            interior = sparePartsInfoStorage.findByIdAndIsDeletedFalse(checkSparePartsRequestDTO.getInteriorId()).get();
        }

        if (checkSparePartsRequestDTO.getWheelsId() != null) {
            if (sparePartsInfoStorage.findByIdAndIsDeletedFalse(checkSparePartsRequestDTO.getWheelsId()).isEmpty()
                    || sparePartsInfoStorage.findByIdAndIsDeletedFalse
                    (checkSparePartsRequestDTO.getWheelsId()).get().getCategory() != SparePartCategory.WHEELS){

                String traceIdStr = MDC.get("traceId");
                UUID traceId = UUIDConverter.fromString(traceIdStr);

                FailureOrderOperationMessage message = FailureOrderOperationMessage.builder()
                        .orderId(checkSparePartsRequestDTO.getOrderId())
                        .comment("wheels not found")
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
                return;
            }
            wheels = sparePartsInfoStorage.findByIdAndIsDeletedFalse(checkSparePartsRequestDTO.getWheelsId()).get();
        }

        if (checkSparePartsRequestDTO.getRudderId() != null) {
            if (sparePartsInfoStorage.findByIdAndIsDeletedFalse(checkSparePartsRequestDTO.getRudderId()).isEmpty()
                    || sparePartsInfoStorage.findByIdAndIsDeletedFalse
                    (checkSparePartsRequestDTO.getRudderId()).get().getCategory() != SparePartCategory.RUDDER){

                String traceIdStr = MDC.get("traceId");
                UUID traceId = UUIDConverter.fromString(traceIdStr);

                FailureOrderOperationMessage message = FailureOrderOperationMessage.builder()
                        .orderId(checkSparePartsRequestDTO.getOrderId())
                        .comment("rudder not found")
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
                return;
            }
            rudder = sparePartsInfoStorage.findByIdAndIsDeletedFalse(checkSparePartsRequestDTO.getRudderId()).get();
        }

        if (checkSparePartsRequestDTO.getTransmissionId() != null) {
            if (sparePartsInfoStorage.findByIdAndIsDeletedFalse(checkSparePartsRequestDTO.getTransmissionId()).isEmpty()
                    || sparePartsInfoStorage.findByIdAndIsDeletedFalse
                    (checkSparePartsRequestDTO.getTransmissionId()).get().getCategory() != SparePartCategory.TRANSMISSION){

                String traceIdStr = MDC.get("traceId");
                UUID traceId = UUIDConverter.fromString(traceIdStr);

                FailureOrderOperationMessage message = FailureOrderOperationMessage.builder()
                        .orderId(checkSparePartsRequestDTO.getOrderId())
                        .comment("transmission not found")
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
                return;
            }
            transmission = sparePartsInfoStorage.findByIdAndIsDeletedFalse(checkSparePartsRequestDTO.getTransmissionId()).get();
        }

        try{
            Car car = new CarBuilder()
                    .withCarModel(carModel)
                    .withCarTarget(CarTarget.ORDER)
                    .withColor(CarColor.EMPTY)
                    .withInterior(interior)
                    .withRudder(rudder)
                    .withTransmission(transmission)
                    .withWheels(wheels)
                    .build();
        } catch (Exception e){

            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage.builder()
                    .orderId(checkSparePartsRequestDTO.getOrderId())
                    .comment(e.getMessage())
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
            } catch (JsonProcessingException ex) {
                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

                throw new ConversionException();
            }
        }

    }
}