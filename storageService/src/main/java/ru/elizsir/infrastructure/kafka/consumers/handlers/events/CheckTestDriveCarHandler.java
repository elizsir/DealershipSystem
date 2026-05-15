package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import ru.elizsir.application.contracts.services.CarsService;
import ru.elizsir.application.dto.request.CheckTestDriveCarRequestDTO;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownEventException;
import ru.elizsir.messages.request.TestDriveOperationMessage;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class CheckTestDriveCarHandler implements StorageEventHandler {
    private final ObjectMapper objectMapper;
    private final CarsService carsService;
    private final String handlerEvent = "check test drive car";
    private StorageEventHandler next;

    @Override
    public void handle(String json, String eventType) {
        String traceId = MDC.get("traceId");

        log.info("CheckTestDriveCarHandler started processing, traceId={}", traceId);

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

        log.info("Processing check test drive car for event: {}, traceId={}", handlerEvent, traceId);

        TestDriveOperationMessage message;
        try {
            message = objectMapper.readValue(json, TestDriveOperationMessage.class);
            log.info("Deserialized message: orderId={}, carId={}, traceId={}",
                    message.getTestDriveId(), message.getCarId(), traceId);
        } catch (Exception e) {
            log.error("Failed to deserialize TestDriveOperationMessage, traceId={}", traceId, e);
            throw new ConversionException();
        }

        try {
            log.info("Checking test drive car: carId={}, orderId={}, traceId={}",
                    message.getCarId(), message.getTestDriveId(), traceId);

            carsService.checkTestDriveCar(new CheckTestDriveCarRequestDTO(
                    message.getCarId(),
                    message.getTestDriveId()
            ));

            log.info("Test drive car checked successfully: orderId={}, carId={}, traceId={}",
                    message.getTestDriveId(), message.getCarId(), traceId);

        } catch (Exception e) {
            log.error("Failed to check test drive car: orderId={}, carId={}, traceId={}",
                    message.getTestDriveId(), message.getCarId(), traceId, e);
            throw e;
        }
    }

    @Override
    public StorageEventHandler setNext(StorageEventHandler handler) {
        this.next = handler;
        return next;
    }
}