package kg.nurtelecom.web_system_personal_account.profile.repository;

import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TariffChangeStatusRepository extends JpaRepository<OutboxEvent, UUID> {

    Optional<OutboxEvent> findByEventIdAndAggregateId(UUID eventId, UUID aggregateId);
}
