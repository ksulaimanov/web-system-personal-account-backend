package kg.nurtelecom.web_system_personal_account.support.payload.response;

import java.util.UUID;

public record SupportTicketListItemResponse(
        UUID id,
        String subject,
        String status,
        String jiraIssueKey
) {
}
