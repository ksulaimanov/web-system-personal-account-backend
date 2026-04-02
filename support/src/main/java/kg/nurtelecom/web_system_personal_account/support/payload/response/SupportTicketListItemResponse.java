package kg.nurtelecom.web_system_personal_account.support.payload.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SupportTicketListItemResponse(
        UUID id,
        String subject,
        String status,
        String jiraIssueKey,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Integer rating
) {
}
