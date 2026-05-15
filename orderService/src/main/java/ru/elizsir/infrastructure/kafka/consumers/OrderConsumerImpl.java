package ru.elizsir.infrastructure.kafka.consumers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.elizsir.application.contracts.kafka.consumers.OrderConsumer;
import ru.elizsir.domain.storages.ProcessedEventsStorage;
import ru.elizsir.events.ProcessedEvent;
import ru.elizsir.infrastructure.kafka.consumers.handlers.events.OrderEventHandler;

import java.util.UUID;

@Slf4j
@Component
public class OrderConsumerImpl implements OrderConsumer {
    private final OrderEventHandler orderEventHandler;
    private final ProcessedEventsStorage processedEventsStorage;
    private final ObjectMapper objectMapper;

    public OrderConsumerImpl(@Qualifier("orderEventHandlerChain") OrderEventHandler orderEventHandler,
                             ProcessedEventsStorage processedEventsStorage,
                             ObjectMapper objectMapper) {
        this.orderEventHandler = orderEventHandler;
        this.processedEventsStorage = processedEventsStorage;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "orders",
            groupId = "order-service-group"
    )
    @Transactional
    public void listen(String json, @Header(KafkaHeaders.RECEIVED_KEY) String eventType) {
        log.info("Received event from Kafka topic: orders, eventType: {}", eventType);

        try {
            JsonNode root = objectMapper.readTree(json);

            String traceIdStr = root.has("traceId") ? root.get("traceId").asText() : null;
            UUID processedId = traceIdStr != null ? UUID.fromString(traceIdStr) : UUID.randomUUID();

            try (MDC.MDCCloseable closeable = MDC.putCloseable("traceId", traceIdStr)) {
                log.info("Processing event: processedId={}, eventType={}, traceId={}",
                        processedId, eventType, traceIdStr);

                if (processedEventsStorage.existsById(processedId)) {
                    log.info("Event already processed, skipping: processedId={}", processedId);
                    return;
                }

                processedEventsStorage.save(new ProcessedEvent(processedId));
                log.info("Event marked as processed: processedId={}", processedId);

                orderEventHandler.handle(json, eventType);

                log.info("Event processed successfully: processedId={}, eventType={}",
                        processedId, eventType);
            }

        } catch (Exception e) {
            log.error("Failed to process event from Kafka topic: orders", e);
            throw new RuntimeException(e);
        }
    }
}