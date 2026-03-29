package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.JiraAdapter;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.JiraAdapterException;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.JiraCreateIssueRequest;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.JiraCreateIssueResponse;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventHandler;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.PermanentOutboxException;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import kg.nurtelecom.web_system_personal_account.support.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
public class JiraTicketCreateHandler implements OutboxEventHandler {

    private static final String AGGREGATE_TYPE = "support_ticket";

    private final SupportTicketRepository supportTicketRepository;
    private final JiraAdapter jiraAdapter;

    @Override
    public String getEventType() {
        return OutboxEventType.TICKET_CREATE_IN_JIRA.getValue();
    }

    @Override
    @Transactional
    public void handleOutboxEvent(OutboxEvent event) {
        validateEvent(event);

        UUID ticketId = event.getAggregateId();
        SupportTicket ticket = findTicketOrThrow(ticketId);

        if (hasExistingJiraKey(ticket)) {
            return;
        }

        createAndUpdateJiraKey(ticketId, ticket);
    }

    private SupportTicket findTicketOrThrow(UUID ticketId) {
        return supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new PermanentOutboxException(
                        "Support ticket not found, ticketId=" + ticketId
                ));
    }

    private boolean hasExistingJiraKey(SupportTicket ticket) {
        return ticket.getJiraIssueKey() != null && !ticket.getJiraIssueKey().isBlank();
    }

    private void createAndUpdateJiraKey(UUID ticketId, SupportTicket ticket) {
        JiraCreateIssueRequest request = mapToJiraRequest(ticket);
        JiraCreateIssueResponse response = jiraAdapter.createIssue(request);
        String issueKey = extractIssueKeyOrThrow(response);

        int updated = supportTicketRepository.setJiraIssueKeyIfAbsent(ticketId, issueKey);

        if (updated == 0) {
            log.warn(
                    "Failed to set jiraIssueKey, ticketId={}, perhaps already set by concurrent process",
                    ticketId
            );
        }
    }

    private String extractIssueKeyOrThrow(JiraCreateIssueResponse response) {
        if (response == null || response.issueKey() == null || response.issueKey().isBlank()) {
            throw new JiraAdapterException("Jira response does not contain issueKey");
        }
        return response.issueKey();
    }

    private void validateEvent(OutboxEvent event) {
        if (event == null) {
            throw new PermanentOutboxException("Outbox event is null");
        }

        if (!getEventType().equals(event.getEventType())) {
            throw new PermanentOutboxException(
                    "Unsupported event type: " + event.getEventType()
            );
        }

        if (!AGGREGATE_TYPE.equals(event.getAggregateType())) {
            throw new PermanentOutboxException(
                    "Unsupported aggregate type: " + event.getAggregateType()
            );
        }

        if (event.getAggregateId() == null) {
            throw new PermanentOutboxException("aggregateId is null");
        }
    }

    private JiraCreateIssueRequest mapToJiraRequest(SupportTicket ticket) {
        return new JiraCreateIssueRequest(
                ticket.getSubject(),
                ticket.getDescription(),
                ticket.getCategory()
        );
    }
}