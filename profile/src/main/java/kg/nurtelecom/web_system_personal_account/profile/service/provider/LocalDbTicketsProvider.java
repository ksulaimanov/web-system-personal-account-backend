package kg.nurtelecom.web_system_personal_account.profile.service.provider;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.OpenTicketDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.TicketsProvider;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import kg.nurtelecom.web_system_personal_account.support.enums.SupportTicketStatus;
import kg.nurtelecom.web_system_personal_account.support.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LocalDbTicketsProvider implements TicketsProvider {

    private static final int FIRST_PAGE_INDEX = 0;

    private static final List<String> OPEN_TICKET_STATUSES = List.of(
            SupportTicketStatus.OPEN.getDisplayName(),
            SupportTicketStatus.IN_PROGRESS.getDisplayName()
    );

    private final SupportTicketRepository supportTicketRepository;

    @Override
    public List<OpenTicketDto> getOpenTickets(UUID userId, int limit) {
        if (userId == null || limit <= 0) {
            return List.of();
        }

        List<SupportTicket> tickets = supportTicketRepository
                .findByUserIdAndStatusInOrderByCreatedAtDesc(
                        userId,
                        OPEN_TICKET_STATUSES,
                        PageRequest.of(FIRST_PAGE_INDEX, limit)
                );

        return tickets.stream()
                .map(this::mapTicket)
                .toList();
    }

    private OpenTicketDto mapTicket(SupportTicket ticket) {
        return new OpenTicketDto(
                ticket.getTicketId(),
                ticket.getSubject(),
                ticket.getStatus(),
                ticket.getCreatedAt().toInstant()
        );
    }
}