package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import ru.elizsir.application.contracts.services.SparePartsService;
import ru.elizsir.application.dto.request.CheckSparePartsRequestDTO;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownEventException;
import ru.elizsir.messages.request.ProductionOrderOperationMessage;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class CheckSparePartsHandler implements StorageEventHandler {
    private final ObjectMapper objectMapper;
    private final SparePartsService sparePartsService;
    private final String handlerEvent = "check spare parts";
    private StorageEventHandler next;

    @Override
    public void handle(String json, String eventType) {
        String traceId = MDC.get("traceId");

        log.info("CheckSparePartsHandler started processing, traceId={}", traceId);

        if (!Objects.equals(eventType, handlerEvent)) {
            log.debug("Event type '{}' does not match handler '{}', passing to next handler, traceId={}",
                    eventType, handlerEvent, traceId);

            if (next == null) {
                log.error("No handler found for event type: {}, traceId={}", eventType, traceId);
                throw new UnknownEventException("Unknown event " + eventType);
            }

            next.handle(json, eventType);
            return;
        }

        log.info("Processing check spare parts for event: {}, traceId={}", handlerEvent, traceId);

        ProductionOrderOperationMessage message;
        try {
            message = objectMapper.readValue(json, ProductionOrderOperationMessage.class);
            log.info("Deserialized message: orderId={}, carModelId={}, wheelsId={}, transmissionId={}, rudderId={}, interiorId={}, traceId={}",
                    message.getOrderId(), message.getCarModelId(), message.getWheelsId(),
                    message.getTransmissionId(), message.getRudderId(), message.getInteriorId(), traceId);
        } catch (Exception e) {
            log.error("Failed to deserialize ProductionOrderOperationMessage, traceId={}", traceId, e);
            throw new ConversionException();
        }

        try {
            log.info("Checking spare parts for order: orderId={}, carModelId={}, traceId={}",
                    message.getOrderId(), message.getCarModelId(), traceId);

            sparePartsService.checkSpareParts(new CheckSparePartsRequestDTO(
                    message.getOrderId(),
                    message.getCarModelId(),
                    message.getWheelsId(),
                    message.getTransmissionId(),
                    message.getRudderId(),
                    message.getInteriorId()
            ));

            log.info("Spare parts checked successfully: orderId={}, carModelId={}, traceId={}",
                    message.getOrderId(), message.getCarModelId(), traceId);

        } catch (Exception e) {
            log.error("Failed to check spare parts: orderId={}, carModelId={}, traceId={}",
                    message.getOrderId(), message.getCarModelId(), traceId, e);
            throw e;
        }
    }

    @Override
    public StorageEventHandler setNext(StorageEventHandler handler) {
        this.next = handler;
        return next;
    }
}