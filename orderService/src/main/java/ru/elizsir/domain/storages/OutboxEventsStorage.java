package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.elizsir.events.OutboxEvent;
import ru.elizsir.events.OutboxEventState;

import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxEventsStorage extends JpaRepository<OutboxEvent, UUID> {
    List<OutboxEvent> findTop100ByOutboxEventStateOrderByCreatedAt(OutboxEventState outboxEventState);
}
