package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import ru.elizsir.application.contracts.services.TestDrivesService;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownEventException;
import ru.elizsir.messages.response.FailureTestDriveOperationMessage;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class CancelTestDriveHandler implements OrderEventHandler {
    private final ObjectMapper objectMapper;
    private final TestDrivesService testDrivesService;
    private final String handlerEvent = "cancel test drive";
    private OrderEventHandler next;

    @Override
    public void handle(String json, String eventType) {
        String traceId = MDC.get("traceId");

        log.info("CancelTestDriveHandler started processing, traceId={}", traceId);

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

        log.info("Processing cancel test drive for event: {}, traceId={}", handlerEvent, traceId);

        FailureTestDriveOperationMessage message;
        try {
            message = objectMapper.readValue(json, FailureTestDriveOperationMessage.class);
            log.info("Deserialized message: orderId={}, comment={}, traceId={}",
                    message.getOrderId(), message.getComment(), traceId);
        } catch (Exception e) {
            log.error("Failed to deserialize FailureTestDriveOperationMessage, traceId={}", traceId, e);
            throw new ConversionException();
        }

        try {
            log.info("Cancelling test drive request: orderId={}, comment={}, traceId={}",
                    message.getOrderId(), message.getComment(), traceId);

            testDrivesService.cancelTestDriveRequest(message.getOrderId(), message.getComment());

            log.info("Test drive request cancelled successfully: orderId={}, traceId={}",
                    message.getOrderId(), traceId);

        } catch (Exception e) {
            log.error("Failed to cancel test drive request: orderId={}, traceId={}",
                    message.getOrderId(), traceId, e);
            throw e;
        }
    }

    @Override
    public OrderEventHandler setNext(OrderEventHandler handler) {
        this.next = handler;
        return next;
    }
}