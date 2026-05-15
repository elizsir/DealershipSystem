package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import ru.elizsir.application.contracts.services.CarsService;
import ru.elizsir.application.dto.request.CheckOrderCarRequestDTO;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownEventException;
import ru.elizsir.messages.request.StockOrderOperationMessage;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class CheckOrderCarHandler implements StorageEventHandler {
    private final ObjectMapper objectMapper;
    private final CarsService carsService;
    private final String handlerEvent = "check order car";
    private StorageEventHandler next;

    @Override
    public void handle(String json, String eventType) {
        String traceId = MDC.get("traceId");

        log.info("CheckOrderCarHandler started processing, traceId={}", traceId);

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

        log.info("Processing check order car for event: {}, traceId={}", handlerEvent, traceId);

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
            log.info("Checking order car: carId={}, orderId={}, traceId={}",
                    message.getCarId(), message.getOrderId(), traceId);

            carsService.checkOrderCar(new CheckOrderCarRequestDTO(message.getCarId(), message.getOrderId()));

            log.info("Order car checked successfully: orderId={}, carId={}, traceId={}",
                    message.getOrderId(), message.getCarId(), traceId);

        } catch (Exception e) {
            log.error("Failed to check order car: orderId={}, carId={}, traceId={}",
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