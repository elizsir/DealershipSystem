package ru.elizsir.infrastructure.kafka.publishers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.elizsir.application.contracts.kafka.publishers.OrderPublisher;
import ru.elizsir.domain.storages.OutboxEventsStorage;
import ru.elizsir.events.OutboxEvent;
import ru.elizsir.events.OutboxEventState;

import java.util.List;

@AllArgsConstructor
@Component
@Slf4j
public class OrderPublisherImpl implements OrderPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic = "storage";
    private final OutboxEventsStorage outboxEventsStorage;

    @Override
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publish() {
        List<OutboxEvent> events = outboxEventsStorage.findTop100ByOutboxEventStateOrderByCreatedAt(OutboxEventState.CREATED);

        if (events.isEmpty()) {
            return;
        }

        log.info("Found {} events to publish", events.size());

        for (OutboxEvent event : events) {
            try (MDC.MDCCloseable closeable = MDC.putCloseable("traceId", event.getTraceId().toString())) {
                log.info("Publishing event: eventId={}, eventType={}, traceId={}",
                        event.getId(), event.getEventType(), event.getTraceId());

                outboxEventsStorage.save(OutboxEvent.builder()
                        .id(event.getId())
                        .json(event.getJson())
                        .createdAt(event.getCreatedAt())
                        .eventType(event.getEventType())
                        .outboxEventState(OutboxEventState.PROCESSING)
                        .traceId(event.getTraceId())
                        .build());

                kafkaTemplate.send(
                        topic,
                        event.getEventType(),
                        event.getJson()
                );

                outboxEventsStorage.save(OutboxEvent.builder()
                        .id(event.getId())
                        .json(event.getJson())
                        .createdAt(event.getCreatedAt())
                        .eventType(event.getEventType())
                        .outboxEventState(OutboxEventState.SENT)
                        .traceId(event.getTraceId())
                        .build());

                log.info("Event published successfully: eventId={}, traceId={}",
                        event.getId(), event.getTraceId());

            } catch (Exception e) {
                log.error("Failed to publish event: eventId={}, traceId={}",
                        event.getId(), event.getTraceId(), e);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .id(event.getId())
                        .json(event.getJson())
                        .createdAt(event.getCreatedAt())
                        .eventType(event.getEventType())
                        .outboxEventState(OutboxEventState.FAILED)
                        .traceId(event.getTraceId())
                        .build());
            }
        }
    }
}