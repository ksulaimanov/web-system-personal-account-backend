package kg.nurtelecom.web_system_personal_account.support.adapter;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.jira.payload.response.JiraIssueCreatedResponse;
import kg.nurtelecom.web_system_personal_account.support.adapter.model.JiraTicketStatusSyncResult;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraFinanceTicketType;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraTechTicketPriority;

public interface SupportTicketAdapter {

    JiraIssueCreatedResponse createTechTicket(String summary, String description, JiraTechTicketPriority priority);

    JiraIssueCreatedResponse createFinanceTicket(String summary, String description, JiraFinanceTicketType financeType);

    JiraIssueCreatedResponse createTariffTicket(String summary, String description);

    JiraIssueCreatedResponse createOtherTicket(String summary, String description);

    JiraTicketStatusSyncResult getTicketStatus(String jiraIssueKey, UUID ticketId);
}