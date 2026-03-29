package kg.nurtelecom.web_system_personal_account.support.payload.response;

import java.util.UUID;

public record SupportTicketStatusResponse(
        UUID ticketId,
        String jiraKey,
        String status,
        String techComment
) {
}