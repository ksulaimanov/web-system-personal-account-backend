package kg.nurtelecom.web_system_personal_account.billing.adapter.profile.mapper;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.OpenTicketDto;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import org.springframework.stereotype.Component;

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
}
