package kg.nurtelecom.web_system_personal_account.support.adapter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.jira.adapter.JiraAdapter;
import kg.nurtelecom.web_system_personal_account.jira.client.JiraClientProperties;
import kg.nurtelecom.web_system_personal_account.jira.payload.request.JiraIssueBody;
import kg.nurtelecom.web_system_personal_account.jira.payload.response.JiraIssueCreatedResponse;
import kg.nurtelecom.web_system_personal_account.jira.payload.response.JiraIssueGetResponse;
import kg.nurtelecom.web_system_personal_account.support.config.JiraIssueMappingProperties;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraFinanceTicketType;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraIssueType;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraTechTicketPriority;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketStatusResponse;
import kg.nurtelecom.web_system_personal_account.support.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class JiraSupportTicketAdapter implements SupportTicketAdapter {

    private final JiraAdapter jiraAdapter;
    private final JiraClientProperties jiraClientProperties;
    private final JiraIssueMappingProperties issueMappingProperties;
    private final SupportTicketRepository repository;

    @Override
    public JiraIssueCreatedResponse createTechTicket(
            String summary, String description, JiraTechTicketPriority priority) {

        JiraIssueBody body = JiraIssueBody.builder()
                .fields(baseFields(summary, description, JiraIssueType.TECH)
                        .priority(JiraIssueBody.Priority.builder()
                                .id(priority.getPriority())
                                .build())
                        .build())
                .build();

        return jiraAdapter.createIssue(body);
    }

    @Override
    public JiraIssueCreatedResponse createFinanceTicket(
            String summary, String description, JiraFinanceTicketType financeType) {

        JiraIssueBody body = JiraIssueBody.builder()
                .fields(baseFields(summary, description, JiraIssueType.FINANCE)
                        .customfield_10039(JiraIssueBody.CustomFieldOption.builder()
                                .value(financeType.getFinanceTicketType())
                                .build())
                        .build())
                .build();

        return jiraAdapter.createIssue(body);
    }

    @Override
    public JiraIssueCreatedResponse createTariffTicket(String summary, String description) {
        return jiraAdapter.createIssue(simpleBody(summary, description, JiraIssueType.TARIFF));
    }

    @Override
    public JiraIssueCreatedResponse createOtherTicket(String summary, String description) {
        return jiraAdapter.createIssue(simpleBody(summary, description, JiraIssueType.OTHER));
    }

    @Override
    public SupportTicketStatusResponse getTicketStatus(String jiraIssueKey, UUID ticketId) {
        JiraIssueGetResponse response = jiraAdapter.getIssue(jiraIssueKey);

        SupportTicket ticket = repository.findSupportTicketByTicketId(ticketId);
        ticket.setStatus(response.statusName());
        ticket.setUpdatedAt(OffsetDateTime.now());
        repository.save(ticket);

        return new SupportTicketStatusResponse(
                ticketId,
                jiraIssueKey,
                response.statusName(),
                response.latestCommentText()
        );
    }

    private JiraIssueBody.Fields.FieldsBuilder baseFields(
            String summary, String description, JiraIssueType issueType) {

        return JiraIssueBody.Fields.builder()
                .project(JiraIssueBody.Project.builder()
                        .key(jiraClientProperties.getProjectKey())
                        .build())
                .summary(summary)
                .description(buildAdfDescription(description))
                .issuetype(JiraIssueBody.IssueType.builder()
                        .id(issueMappingProperties.resolveIssueTypeId(issueType))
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