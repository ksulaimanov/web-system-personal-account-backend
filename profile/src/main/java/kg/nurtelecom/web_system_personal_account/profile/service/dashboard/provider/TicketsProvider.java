package kg.nurtelecom.web_system_personal_account.profile.service.dashboard.provider;

import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.OpenTicketDto;

public interface TicketsProvider {

    List<OpenTicketDto> getOpenTickets(UUID userId, int limit);
}
