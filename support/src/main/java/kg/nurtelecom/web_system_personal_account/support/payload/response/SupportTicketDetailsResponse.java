package kg.nurtelecom.web_system_personal_account.support.payload.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SupportTicketDetailsResponse(
        UUID ticketId,
        String jiraKey,
        String status,
        String techComment,
        String subject,
        String description,
        String category,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Integer rating
) {
}
