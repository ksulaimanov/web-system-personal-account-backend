package kg.nurtelecom.web_system_personal_account.support.port;

import java.util.UUID;

public interface SupportOutboxPort {
    void scheduleJiraTicketCreation(UUID ticketId);
    void scheduleJiraTicketRating(UUID ticketId);
}