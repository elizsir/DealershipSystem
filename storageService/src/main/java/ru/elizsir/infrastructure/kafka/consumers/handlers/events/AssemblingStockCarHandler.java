package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import ru.elizsir.application.contracts.services.AssemblyOrdersService;
import ru.elizsir.application.dto.request.AssemblyStockOrderRequestDTO;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownEventException;
import ru.elizsir.messages.request.StockOrderOperationMessage;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class AssemblingStockCarHandler implements StorageEventHandler {
    private final ObjectMapper objectMapper;
    private final AssemblyOrdersService assemblyOrdersService;
    private final String handlerEvent = "assembling stock car";
    private StorageEventHandler next;

    @Override
    public void handle(String json, String eventType) {
        String traceId = MDC.get("traceId");

        log.info("AssemblingStockCarHandler started processing, traceId={}", traceId);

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

        log.info("Processing stock order for event: {}, traceId={}", handlerEvent, traceId);

        StockOrderOperationMessage message;
        try {
            message = objectMapper.readValue(json, StockOrderOperationMessage.class);
            log.info("Deserialized message: orderId={}, carId={}, traceId={}",
                    message.getOrderId(), message.getCarId(), traceId);
        } catch (Exception e) {
            log.error("Failed to deserialize StockOrderOperationMessage, traceId={}", traceId, e);
            throw new ConversionException();
        }

        try {
            log.info("Creating assembly stock order: orderId={}, carId={}, traceId={}",
                    message.getOrderId(), message.getCarId(), traceId);

            assemblyOrdersService.createAssemblyStockOrder(new AssemblyStockOrderRequestDTO(
                    message.getOrderId(),
                    message.getCarId()
            ));

            log.info("Assembly stock order created successfully: orderId={}, carId={}, traceId={}",
                    message.getOrderId(), message.getCarId(), traceId);

        } catch (Exception e) {
            log.error("Failed to create assembly stock order: orderId={}, carId={}, traceId={}",
                    message.getOrderId(), message.getCarId(), traceId, e);
            throw e;
        }
    }

    @Override
    public StorageEventHandler setNext(StorageEventHandler handler) {
        this.next = handler;
        return next;
    }
}