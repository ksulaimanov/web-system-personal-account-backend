package kg.nurtelecom.web_system_personal_account.support.service;

import jakarta.transaction.Transactional;
import kg.nurtelecom.web_system_personal_account.common.exception.support.SupportTicketNotFoundException;
import kg.nurtelecom.web_system_personal_account.support.adapter.SupportTicketAdapter;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraIssueType;
import kg.nurtelecom.web_system_personal_account.support.enums.SupportTicketStatus;
import kg.nurtelecom.web_system_personal_account.support.payload.request.SupportTicketCreateRequest;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketDetailResponse;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketStatusResponse;
import kg.nurtelecom.web_system_personal_account.support.port.SupportOutboxPort;
import kg.nurtelecom.web_system_personal_account.support.port.SupportOutboxQueryPort;
import kg.nurtelecom.web_system_personal_account.support.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupportTicketServiceDefault implements SupportTicketService {

    private final SupportTicketRepository repository;
    private final SupportOutboxPort outboxPort;
    private final SupportOutboxQueryPort outboxQueryPort;
    private final SupportTicketAdapter jiraAdapter;

    @Override
    @Transactional
    public UUID createTicket(UUID userId, SupportTicketCreateRequest request) {
        validateRequest(request);

        SupportTicket ticket = buildTicket(userId, request);
        repository.save(ticket);

        outboxPort.scheduleJiraTicketCreation(ticket.getTicketId());

        log.info("Создан тикет поддержки: ticketId={}, category={}, userId={}",
                ticket.getTicketId(), ticket.getCategory(), userId);

        return ticket.getTicketId();
    }

    @Override
    public SupportTicketStatusResponse getTicketStatus(UUID userId, UUID ticketId) {
        SupportTicket ticket = repository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Тикет не найден: " + ticketId));

        if (!ticket.getUserId().equals(userId)) {
            throw new SecurityException("Нет доступа к тикету: " + ticketId);
        }

        if (ticket.getJiraIssueKey() == null) {
            log.warn("jiraIssueKey ещё не записан для ticketId={}", ticketId);
            return new SupportTicketStatusResponse(ticketId, null, ticket.getStatus(), null);
        }

        return jiraAdapter.getTicketStatus(ticket.getJiraIssueKey(), ticketId);
    }

    @Override
    public SupportTicketDetailResponse getTicketDetail(UUID userId, UUID ticketId) {
        SupportTicket ticket = repository.findByTicketIdAndUserId(ticketId, userId)
                .orElseThrow(() -> new SupportTicketNotFoundException(ticketId));

        String syncStatus = outboxQueryPort.resolveSyncStatus(ticketId);

        return new SupportTicketDetailResponse(
                ticket.getTicketId(),
                ticket.getSubject(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getResolution(),
                ticket.getJiraIssueKey(),
                syncStatus,
                List.of(),
                List.of(),
                null,
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }

    private void validateRequest(SupportTicketCreateRequest request) {
        if (request.issueType() == JiraIssueType.TECH && request.priority() == null) {
            throw new IllegalArgumentException(
                    "Поле priority обязательно для технической заявки (TECH)");
        }
        if (request.issueType() == JiraIssueType.FINANCE && request.financeType() == null) {
            throw new IllegalArgumentException(
                    "Поле financeType обязательно для финансовой заявки (FINANCE)");
        }
    }

    private SupportTicket buildTicket(UUID userId, SupportTicketCreateRequest request) {
        SupportTicket ticket = new SupportTicket();
        ticket.setTicketId(UUID.randomUUID());
        ticket.setUserId(userId);
        ticket.setSubject(request.subject());
        ticket.setDescription(request.description());
        ticket.setCategory(request.issueType().name());


        if (request.priority() != null) {
            ticket.setPriority(request.priority().name());
        }
        if (request.financeType() != null) {
            ticket.setFinanceSubtype(request.financeType().name());
        }

        ticket.setStatus(SupportTicketStatus.OPEN.getDisplayName());
        ticket.setCreatedAt(OffsetDateTime.now());
        ticket.setUpdatedAt(OffsetDateTime.now());

        return ticket;
    }
}