package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import org.springframework.stereotype.Component;

@Component
public class StubJiraAdapter implements JiraAdapter {
    @Override
    public JiraCreateIssueResponse createIssue(JiraCreateIssueRequest request) {
        if (request == null) {
            throw new JiraPermanentException("Jira request is null");
        }

        if (request.summary() == null || request.summary().isBlank()) {
            throw new JiraPermanentException("Jira summary is empty");
        }

        return new JiraCreateIssueResponse("TEST-123");
    }
}
