package kg.nurtelecom.web_system_personal_account.billing.adapter.profile.mapper;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.OpenTicketDto;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.time.Instant;

@Component
public class DefaultSupportTicketProfileMapper implements SupportTicketProfileMapper {

    @Override
    public OpenTicketDto mapToOpenTicketDto(SupportTicket ticket) {
        if (ticket == null) {
            return null;
        }
        String ticketIdAsString = ticket.getTicketId().toString();
        String ticketSubject = ticket.getSubject();
        String ticketStatus = ticket.getStatus();
        Instant ticketCreatedAt = ticket.getCreatedAt().toInstant();
        return new OpenTicketDto(ticketIdAsString, ticketSubject, ticketStatus, ticketCreatedAt);
    }

    @Override
    public List<OpenTicketDto> mapToOpenTicketDtoList(List<SupportTicket> tickets) {
        if (tickets == null) {
            return List.of();
        }
        List<OpenTicketDto> openTickets = new ArrayList<>(tickets.size());
        for (SupportTicket ticket : tickets) {
            if (ticket == null) {
                continue;
            }
            OpenTicketDto mappedTicket = mapToOpenTicketDto(ticket);
            if (mappedTicket != null) {
                openTickets.add(mappedTicket);
            }
        }
        return openTickets;
    }
}
