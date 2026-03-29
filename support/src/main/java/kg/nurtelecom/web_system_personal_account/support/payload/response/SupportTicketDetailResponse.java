package kg.nurtelecom.web_system_personal_account.support.payload.response;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record SupportTicketDetailResponse(
        UUID ticketId,
        String subject,
        String description,
        String category,
        String priority,
        String status,
        String resolution,
        String jiraIssueKey,
        String syncStatus,
        List<Object> comments,
        List<Object> attachments,
        Object rating,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}

