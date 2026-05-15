package ru.elizsir.domain.storages;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.elizsir.events.ProcessedEvent;

import java.util.UUID;

@Repository
public interface ProcessedEventsStorage extends JpaRepository<ProcessedEvent, UUID> {
}