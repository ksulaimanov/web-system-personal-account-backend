package kg.nurtelecom.web_system_personal_account.jira.adapter;

import kg.nurtelecom.web_system_personal_account.jira.payload.request.JiraIssueBody;
import kg.nurtelecom.web_system_personal_account.jira.payload.response.JiraIssueCreatedResponse;
import kg.nurtelecom.web_system_personal_account.jira.payload.response.JiraIssueGetResponse;

public interface JiraAdapter {
    JiraIssueCreatedResponse createIssue(JiraIssueBody request);

    JiraIssueGetResponse getIssue(String issueKey);

    void updateIssue(String issueKey, JiraIssueBody body);
}