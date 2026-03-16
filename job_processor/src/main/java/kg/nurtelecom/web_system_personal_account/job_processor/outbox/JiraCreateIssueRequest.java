package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

public record JiraCreateIssueRequest(
        String summary,
        String description,
        String category
) {
}
