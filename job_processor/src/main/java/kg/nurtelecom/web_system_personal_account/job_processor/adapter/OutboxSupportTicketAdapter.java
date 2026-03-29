package kg.nurtelecom.web_system_personal_account.job_processor.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventRepository;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxStatus;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.OutboxEventType;
import kg.nurtelecom.web_system_personal_account.support.port.SupportOutboxPort;
import kg.nurtelecom.web_system_personal_account.support.port.SupportOutboxQueryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxSupportTicketAdapter implements SupportOutboxPort, SupportOutboxQueryPort {

    private static final String AGGREGATE_TYPE = "support_ticket";

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void scheduleJiraTicketCreation(UUID ticketId) {
        OutboxEvent event = new OutboxEvent();
        event.setAggregateType(AGGREGATE_TYPE);
        event.setAggregateId(ticketId);
        event.setEventType(OutboxEventType.TICKET_CREATE_IN_JIRA.getValue());
        event.setStatus(OutboxStatus.PENDING);

        ObjectNode emptyPayload = objectMapper.createObjectNode();
        event.setPayload(emptyPayload);

        outboxEventRepository.save(event);

        log.debug("Outbox-событие ticket.create_in_jira запланировано для ticketId={}", ticketId);
    }

    @Override
    public String resolveSyncStatus(UUID ticketId) {
        return outboxEventRepository
                .findTopByAggregateIdAndAggregateTypeOrderByCreatedAtDesc(ticketId, AGGREGATE_TYPE)
                .map(event -> event.getStatus().name())
                .orElse(null);
    }
}