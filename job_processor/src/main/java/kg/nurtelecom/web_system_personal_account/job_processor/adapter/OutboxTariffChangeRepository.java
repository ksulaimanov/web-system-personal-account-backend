package kg.nurtelecom.web_system_personal_account.job_processor.adapter;

import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OutboxTariffChangeRepository extends JpaRepository<OutboxEvent, UUID> {

    Optional<OutboxEvent> findFirstByAggregateTypeAndAggregateIdAndStatusInOrderByCreatedAtDesc(
            String aggregateType,
            UUID aggregateId,
            List<OutboxStatus> statuses
    );
}