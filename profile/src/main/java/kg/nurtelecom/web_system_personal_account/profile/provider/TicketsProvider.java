package kg.nurtelecom.web_system_personal_account.profile.provider;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.OpenTicketDto;

import java.util.List;
import java.util.UUID;

public interface TicketsProvider {

    List<OpenTicketDto> getOpenTickets(UUID userId, int limit);
}

