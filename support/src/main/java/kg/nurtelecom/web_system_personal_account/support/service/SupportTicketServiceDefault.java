package kg.nurtelecom.web_system_personal_account.support.service;

import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import kg.nurtelecom.web_system_personal_account.common.exception.jira.TicketNotFoundException;
import kg.nurtelecom.web_system_personal_account.support.adapter.model.JiraTicketStatusSyncResult;
import kg.nurtelecom.web_system_personal_account.support.adapter.SupportTicketAdapter;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraIssueType;
import kg.nurtelecom.web_system_personal_account.support.enums.SupportTicketStatus;
import kg.nurtelecom.web_system_personal_account.support.mapper.SupportTicketMapper;
import kg.nurtelecom.web_system_personal_account.support.payload.request.SupportTicketCreateRequest;
import kg.nurtelecom.web_system_personal_account.support.payload.request.TicketRatingRequest;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketDetailsResponse;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketListItemResponse;
import kg.nurtelecom.web_system_personal_account.support.port.SupportOutboxPort;
import kg.nurtelecom.web_system_personal_account.support.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class SupportTicketServiceDefault implements SupportTicketService {

    private final SupportTicketRepository repository;
    private final SupportOutboxPort outboxPort;
    private final SupportTicketAdapter jiraAdapter;
    private final SupportTicketMapper mapper;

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
    @Transactional
    public SupportTicketDetailsResponse getTicketStatus(UUID userId, UUID ticketId) {
        SupportTicket ticket = repository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Тикет не найден: " + ticketId));

        validateAccess(userId, ticket);

        syncTicketWithJiraIfNeeded(ticket);

        return new SupportTicketDetailsResponse(
                ticket.getTicketId(),
                ticket.getJiraIssueKey(),
                ticket.getStatus(),
                ticket.getResolution(),
                ticket.getSubject(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getRating()
        );
    }

    @Override
    @Transactional
    public List<SupportTicketListItemResponse> getUserTickets(UUID userId) {
        List<SupportTicket> supportTickets = repository.findByUserIdOrderByCreatedAtDesc(userId);

        for (SupportTicket ticket : supportTickets) {
            syncTicketWithJiraIfNeeded(ticket);
        }

        return supportTickets.stream()
                .map(mapper::toSupportTicketListItemResponse)
                .toList();
    }

    private void syncTicketWithJiraIfNeeded(SupportTicket ticket) {
        if (isClosed(ticket.getStatus())) {
            return;
        }

        if (ticket.getJiraIssueKey() == null || ticket.getJiraIssueKey().isBlank()) {
            log.warn("jiraIssueKey ещё не записан для ticketId={}", ticket.getTicketId());
            return;
        }

        JiraTicketStatusSyncResult jiraResponse =
                jiraAdapter.getTicketStatus(ticket.getJiraIssueKey(), ticket.getTicketId());

        boolean changed = false;

        if (!Objects.equals(ticket.getStatus(), jiraResponse.status())) {
            ticket.setStatus(jiraResponse.status());
            changed = true;
        }

        if (!Objects.equals(ticket.getResolution(), jiraResponse.techComment())) {
            ticket.setResolution(jiraResponse.techComment());
            changed = true;
        }

        if (changed) {
            ticket.setUpdatedAt(OffsetDateTime.now());
            repository.save(ticket);

            log.info("Тикет обновлён из Jira: ticketId={}, status={}, resolution={}",
                    ticket.getTicketId(),
                    ticket.getStatus(),
                    ticket.getResolution());
        }
    }

    @Override
    @Transactional
    public void rateTicket(UUID userId, UUID ticketId, TicketRatingRequest request) {
        SupportTicket ticket = repository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Тикет не найден: " + ticketId));

        validateAccess(userId, ticket);
        syncTicketWithJiraIfNeeded(ticket);

        String status = ticket.getStatus();
        boolean isResolved = SupportTicketStatus.RESOLVED.getDisplayName().equals(status)
                || SupportTicketStatus.RESOLVED.name().equals(status);

        if (!isResolved) {
            throw new IllegalStateException(
                    "Оценку можно поставить только после перехода тикета в статус «Решена»"
            );
        }

        ticket.setRating(request.rating());
        ticket.setUpdatedAt(OffsetDateTime.now());
        repository.save(ticket);

        outboxPort.scheduleJiraTicketRating(ticketId);

        log.info("Тикет оценён: ticketId={}, rating={}, userId={}",
                ticketId, request.rating(), userId);
    }

    private void validateAccess(UUID userId, SupportTicket ticket) {
        if (!ticket.getUserId().equals(userId)) {
            throw new SecurityException("Нет доступа к тикету: " + ticket.getTicketId());
        }
    }

    private boolean isClosed(String status) {
        return Objects.equals(status, SupportTicketStatus.CLOSED.name())
                || Objects.equals(status, SupportTicketStatus.CLOSED.getDisplayName());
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