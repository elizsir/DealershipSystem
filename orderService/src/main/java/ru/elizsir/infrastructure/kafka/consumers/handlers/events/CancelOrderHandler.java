package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import ru.elizsir.application.contracts.services.ProductionOrdersService;
import ru.elizsir.application.contracts.services.StockOrdersService;
import ru.elizsir.domain.storages.ProcessedEventsStorage;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownEventException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownOrderTypeException;
import ru.elizsir.messages.response.FailureOrderOperationMessage;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class CancelOrderHandler implements OrderEventHandler {
    private final ObjectMapper objectMapper;
    private final StockOrdersService stockOrdersService;
    private final ProductionOrdersService productionOrdersService;
    private final String handlerEvent = "cancel order";
    private OrderEventHandler next;
    private final ProcessedEventsStorage processedEventsStorage;

    @Override
    public void handle(String json, String eventType) {
        String traceId = MDC.get("traceId");

        log.info("CancelOrderHandler started processing, traceId={}", traceId);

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

        log.info("Processing cancel order for event: {}, traceId={}", handlerEvent, traceId);

        FailureOrderOperationMessage message;
        try {
            message = objectMapper.readValue(json, FailureOrderOperationMessage.class);
            log.info("Deserialized message: orderId={}, orderType={}, comment={}, traceId={}",
                    message.getOrderId(), message.getOrderType(), message.getComment(), traceId);
        } catch (Exception e) {
            log.error("Failed to deserialize FailureOrderOperationMessage, traceId={}", traceId, e);
            throw new ConversionException();
        }

        try {
            log.info("Cancelling order: orderId={}, orderType={}, traceId={}",
                    message.getOrderId(), message.getOrderType(), traceId);

            switch (message.getOrderType()) {
                case "stock":
                    log.debug("Processing stock order cancellation: orderId={}, traceId={}",
                            message.getOrderId(), traceId);
                    stockOrdersService.cancelOrder(message.getOrderId(), message.getComment());
                    log.info("Stock order cancelled successfully: orderId={}, traceId={}",
                            message.getOrderId(), traceId);
                    break;

                case "production":
                    log.debug("Processing production order cancellation: orderId={}, traceId={}",
                            message.getOrderId(), traceId);
                    productionOrdersService.cancelOrder(message.getOrderId(), message.getComment());
                    log.info("Production order cancelled successfully: orderId={}, traceId={}",
                            message.getOrderId(), traceId);
                    break;

                default:
                    log.error("Unknown order type: {}, orderId={}, traceId={}",
                            message.getOrderType(), message.getOrderId(), traceId);
                    throw new UnknownOrderTypeException("Unknown order type " + message.getOrderType());
            }

        } catch (UnknownOrderTypeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to cancel order: orderId={}, orderType={}, traceId={}",
                    message.getOrderId(), message.getOrderType(), traceId, e);
            throw e;
        }
    }

    @Override
    public OrderEventHandler setNext(OrderEventHandler handler) {
        this.next = handler;
        return next;
    }
}