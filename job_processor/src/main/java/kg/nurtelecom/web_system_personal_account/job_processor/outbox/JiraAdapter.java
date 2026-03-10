package kg.nurtelecom.web_system_personal_account.job_processor.outbox;


public interface JiraAdapter {
    JiraCreateIssueResponse createIssue(JiraCreateIssueRequest request) throws Exception;
}
