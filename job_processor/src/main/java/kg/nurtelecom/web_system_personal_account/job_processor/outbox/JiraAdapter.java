package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import org.springframework.stereotype.Component;

@Component
public interface JiraAdapter {
    JiraCreateIssueResponse createIssue(JiraCreateIssueRequest request) throws Exception;
}
