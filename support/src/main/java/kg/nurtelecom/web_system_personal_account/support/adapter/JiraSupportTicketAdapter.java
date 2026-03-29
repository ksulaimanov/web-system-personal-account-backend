package kg.nurtelecom.web_system_personal_account.support.adapter;

import kg.nurtelecom.web_system_personal_account.jira.adapter.JiraAdapter;
import kg.nurtelecom.web_system_personal_account.jira.client.JiraClientProperties;
import kg.nurtelecom.web_system_personal_account.jira.payload.request.JiraIssueBody;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraIssueType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JiraSupportTicketAdapter implements SupportTicketAdapter {

    private final JiraAdapter jiraAdapter;
    private final JiraClientProperties properties;

    private JiraIssueBody.Fields.FieldsBuilder baseFields(
            String summary, String description, JiraIssueType issueType) {

        return JiraIssueBody.Fields.builder()
                .project(JiraIssueBody.Project.builder()
                        .key(properties.getProjectKey())
                        .build())
                .summary(summary)
                .description(buildAdfDescription(description))
                .issuetype(JiraIssueBody.IssueType.builder()
                        .id(issueType.getId())
                        .build());
    }

    private JiraIssueBody simpleBody(String summary, String description, JiraIssueType issueType) {
        return JiraIssueBody.builder()
                .fields(baseFields(summary, description, issueType).build())
                .build();
    }

    private JiraIssueBody.Description buildAdfDescription(String text) {
        return JiraIssueBody.Description.builder()
                .type("doc")
                .version(1)
                .content(List.of(
                        JiraIssueBody.Content.builder()
                                .type("paragraph")
                                .content(List.of(
                                        JiraIssueBody.Text.builder()
                                                .type("text")
                                                .text(text)
                                                .build()
                                ))
                                .build()
                ))
                .build();
    }
}