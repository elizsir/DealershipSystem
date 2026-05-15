package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import ru.elizsir.application.contracts.services.ProductionOrdersService;
import ru.elizsir.application.contracts.services.StockOrdersService;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownEventException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownOrderTypeException;
import ru.elizsir.messages.response.SuccessOrderOperationMessage;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReadyOrderHandler implements OrderEventHandler {
    private final ObjectMapper objectMapper;
    private final StockOrdersService stockOrdersService;
    private final ProductionOrdersService productionOrdersService;
    private final String handlerEvent = "ready";
    private OrderEventHandler next;

    @Override
    public void handle(String json, String eventType) {
        String traceId = MDC.get("traceId");

        log.info("ReadyOrderHandler started processing, traceId={}", traceId);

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

        log.info("Processing ready order for event: {}, traceId={}", handlerEvent, traceId);

        SuccessOrderOperationMessage message;
        try {
            message = objectMapper.readValue(json, SuccessOrderOperationMessage.class);
            log.info("Deserialized message: orderId={}, orderType={}, traceId={}",
                    message.getOrderId(), message.getOrderType(), traceId);
        } catch (Exception e) {
            log.error("Failed to deserialize SuccessOrderOperationMessage, traceId={}", traceId, e);
            throw new ConversionException();
        }

        try {
            log.info("Setting order as ready: orderId={}, orderType={}, traceId={}",
                    message.getOrderId(), message.getOrderType(), traceId);

            switch (message.getOrderType()) {
                case "stock":
                    log.debug("Processing stock order ready: orderId={}, traceId={}",
                            message.getOrderId(), traceId);
                    stockOrdersService.readyOrder(message.getOrderId());
                    log.info("Stock order set as ready successfully: orderId={}, traceId={}",
                            message.getOrderId(), traceId);
                    break;

                case "production":
                    log.debug("Processing production order ready: orderId={}, traceId={}",
                            message.getOrderId(), traceId);
                    productionOrdersService.readyOrder(message.getOrderId());
                    log.info("Production order set as ready successfully: orderId={}, traceId={}",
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
            log.error("Failed to set order as ready: orderId={}, orderType={}, traceId={}",
                    message.getOrderId(), message.getOrderType(), traceId, e);
            throw e;
        }
    }

    @Override
    public OrderEventHandler setNext(OrderEventHandler handler) {
        this.next = handler;
        log.debug("Next handler set in ReadyOrderHandler: {}",
                handler.getClass().getSimpleName());
        return next;
    }
}