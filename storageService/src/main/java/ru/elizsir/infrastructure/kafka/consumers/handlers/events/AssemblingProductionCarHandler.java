package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import ru.elizsir.application.contracts.services.AssemblyOrdersService;
import ru.elizsir.application.dto.request.AssemblyProductionOrderRequestDTO;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownEventException;
import ru.elizsir.messages.request.ProductionOrderOperationMessage;

import java.util.Objects;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AssemblingProductionCarHandler implements StorageEventHandler {
    private final ObjectMapper objectMapper;
    private final AssemblyOrdersService assemblyOrdersService;
    private final String handlerEvent = "assembling production car";
    private StorageEventHandler next;

    @Override
    public void handle(String json, String eventType) {
        String traceId = MDC.get("traceId");

        log.info("AssemblingProductionCarHandler started processing, traceId={}", traceId);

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

        log.info("Processing production order for event: {}, traceId={}", handlerEvent, traceId);

        ProductionOrderOperationMessage message;
        try {
            message = objectMapper.readValue(json, ProductionOrderOperationMessage.class);
            log.info("Deserialized message: orderId={}, carModelId={}, traceId={}",
                    message.getOrderId(), message.getCarModelId(), traceId);
        } catch (Exception e) {
            log.error("Failed to deserialize ProductionOrderOperationMessage, traceId={}", traceId, e);
            throw new ConversionException();
        }

        try {
            log.info("Creating assembly production order: orderId={}, traceId={}",
                    message.getOrderId(), traceId);

            assemblyOrdersService.createAssemblyProductionOrder(new AssemblyProductionOrderRequestDTO(
                    message.getOrderId(),
                    message.getCarModelId(),
                    message.getRudderId(),
                    message.getWheelsId(),
                    message.getTransmissionId(),
                    message.getInteriorId(),
                    message.getColor()
            ));

            log.info("Assembly production order created successfully: orderId={}, traceId={}",
                    message.getOrderId(), traceId);

        } catch (Exception e) {
            log.error("Failed to create assembly production order: orderId={}, traceId={}",
                    message.getOrderId(), traceId, e);
            throw e;
        }
    }

    @Override
    public StorageEventHandler setNext(StorageEventHandler handler) {
        this.next = handler;
        return next;
    }
}