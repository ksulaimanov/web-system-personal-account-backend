package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.JiraAdapter;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.JiraAdapterException;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.JiraCreateIssueRequest;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.JiraCreateIssueResponse;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventHandler;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.PermanentOutboxException;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventHandler;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.PermanentOutboxException;
import kg.nurtelecom.web_system_personal_account.jira.payload.response.JiraIssueCreatedResponse;
import kg.nurtelecom.web_system_personal_account.support.adapter.SupportTicketAdapter;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraFinanceTicketType;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraIssueType;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraTechTicketPriority;
import kg.nurtelecom.web_system_personal_account.support.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class JiraTicketCreateHandler implements OutboxEventHandler {

    private static final String AGGREGATE_TYPE = "support_ticket";

    private final SupportTicketRepository supportTicketRepository;
    private final SupportTicketAdapter supportTicketAdapter;

    @Override
    public String getEventType() {
        return OutboxEventType.TICKET_CREATE_IN_JIRA.getValue();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleOutboxEvent(OutboxEvent event) {
        validateEvent(event);

        UUID ticketId = event.getAggregateId();
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new PermanentOutboxException(
                        "SupportTicket не найден, ticketId=" + ticketId));

        if (ticket.getJiraIssueKey() != null && !ticket.getJiraIssueKey().isBlank()) {
            log.info("JiraTicketCreateHandler: задача уже создана, ticketId={}, jiraKey={}",
                    ticketId, ticket.getJiraIssueKey());
            return;
        }

        JiraIssueCreatedResponse jiraResponse = createJiraIssue(ticket);

        int updated = supportTicketRepository.setJiraIssueKeyIfAbsent(ticketId, jiraResponse.key());
        if (updated == 0) {
            log.warn("JiraTicketCreateHandler: jiraIssueKey уже проставлен параллельным процессом, ticketId={}", ticketId);
        } else {
            log.info("JiraTicketCreateHandler: Jira-задача создана и key сохранён, ticketId={}, jiraKey={}",
                    ticketId, jiraResponse.key());
        }
    }

    private JiraIssueCreatedResponse createJiraIssue(SupportTicket ticket) {
        JiraIssueType issueType = parseIssueType(ticket.getCategory(), ticket.getTicketId());

        return switch (issueType) {
            case TECH    -> createTechIssue(ticket);
            case FINANCE -> createFinanceIssue(ticket);
            case TARIFF  -> supportTicketAdapter.createTariffTicket(ticket.getSubject(), ticket.getDescription());
            case OTHER   -> supportTicketAdapter.createOtherTicket(ticket.getSubject(), ticket.getDescription());
        };
    }

    private JiraIssueCreatedResponse createTechIssue(SupportTicket ticket) {
        if (ticket.getPriority() == null || ticket.getPriority().isBlank()) {
            throw new PermanentOutboxException("TECH-тикет без priority, ticketId=" + ticket.getTicketId());
        }
        JiraTechTicketPriority priority;
        try {
            priority = JiraTechTicketPriority.valueOf(ticket.getPriority());
        } catch (IllegalArgumentException e) {
            throw new PermanentOutboxException(
                    "Неизвестный priority=" + ticket.getPriority() + ", ticketId=" + ticket.getTicketId());
        }
        return supportTicketAdapter.createTechTicket(ticket.getSubject(), ticket.getDescription(), priority);
    }

    private JiraIssueCreatedResponse createFinanceIssue(SupportTicket ticket) {
        if (ticket.getFinanceSubtype() == null || ticket.getFinanceSubtype().isBlank()) {
            throw new PermanentOutboxException("FINANCE-тикет без financeSubtype, ticketId=" + ticket.getTicketId());
        }
        JiraFinanceTicketType financeType;
        try {
            financeType = JiraFinanceTicketType.valueOf(ticket.getFinanceSubtype());
        } catch (IllegalArgumentException e) {
            throw new PermanentOutboxException(
                    "Неизвестный financeSubtype=" + ticket.getFinanceSubtype() + ", ticketId=" + ticket.getTicketId());
        }
        return supportTicketAdapter.createFinanceTicket(ticket.getSubject(), ticket.getDescription(), financeType);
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

    private JiraIssueType parseIssueType(String category, UUID ticketId) {
        try {
            return JiraIssueType.valueOf(category);
        } catch (IllegalArgumentException e) {
            throw new PermanentOutboxException(
                    "Неизвестная категория тикета=" + category + ", ticketId=" + ticketId);
        }
    }
}