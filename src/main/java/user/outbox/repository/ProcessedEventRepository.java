package user.outbox.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import user.outbox.model.ProcessedEvent;

import java.util.UUID;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, Long> {

    boolean existsByEventId(UUID eventId);


}