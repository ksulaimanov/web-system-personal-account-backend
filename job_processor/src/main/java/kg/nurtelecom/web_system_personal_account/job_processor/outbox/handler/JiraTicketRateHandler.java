package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.jira.adapter.JiraAdapter;
import kg.nurtelecom.web_system_personal_account.jira.payload.request.JiraIssueBody;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventHandler;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.PermanentOutboxException;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import kg.nurtelecom.web_system_personal_account.support.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class JiraTicketRateHandler implements OutboxEventHandler {

    private static final String AGGREGATE_TYPE = "support_ticket";

    private final SupportTicketRepository supportTicketRepository;
    private final JiraAdapter jiraAdapter;

    @Override
    public String getEventType() {
        return OutboxEventType.TICKET_RATE_IN_JIRA.getValue();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleOutboxEvent(OutboxEvent event) {
        validateEvent(event);

        UUID ticketId = event.getAggregateId();
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new PermanentOutboxException(
                        "SupportTicket не найден, ticketId=" + ticketId));

        if (ticket.getJiraIssueKey() == null || ticket.getJiraIssueKey().isBlank()) {
            throw new IllegalStateException(
                    "jiraIssueKey ещё не проставлен для ticketId=" + ticketId
                            + ", outbox будет повторён");
        }

        if (ticket.getRating() == null) {
            throw new PermanentOutboxException(
                    "Оценка не задана для ticketId=" + ticketId);
        }

        JiraIssueBody body = JiraIssueBody.builder()
                .fields(JiraIssueBody.Fields.builder()
                        .customfield_10040(JiraIssueBody.CustomFieldOption.builder()
                                .value(String.valueOf(ticket.getRating()))
                                .build())
                        .build())
                .build();

        jiraAdapter.updateIssue(ticket.getJiraIssueKey(), body);

        log.info("JiraTicketRateHandler: оценка {} выставлена в Jira для ticketId={}, jiraKey={}",
                ticket.getRating(), ticketId, ticket.getJiraIssueKey());
    }

    private void validateEvent(OutboxEvent event) {
        if (event == null) {
            throw new PermanentOutboxException("Outbox event is null");
        }
        if (!getEventType().equals(event.getEventType())) {
            throw new PermanentOutboxException("Неподдерживаемый eventType: " + event.getEventType());
        }
        if (!AGGREGATE_TYPE.equals(event.getAggregateType())) {
            throw new PermanentOutboxException("Неподдерживаемый aggregateType: " + event.getAggregateType());
        }
        if (event.getAggregateId() == null) {
            throw new PermanentOutboxException("aggregateId is null");
        }
    }
}