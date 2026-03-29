package kg.nurtelecom.web_system_personal_account.support.adapter;

import kg.nurtelecom.web_system_personal_account.support.enums.JiraFinanceTicketType;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraTechTicketPriority;
import kg.nurtelecom.web_system_personal_account.jira.payload.response.JiraIssueCreatedResponse;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketStatusResponse;

import java.util.UUID;

public interface SupportTicketAdapter {

    JiraIssueCreatedResponse createTechTicket(String summary, String description, JiraTechTicketPriority priority);

    JiraIssueCreatedResponse createFinanceTicket(String summary, String description, JiraFinanceTicketType financeType);

    JiraIssueCreatedResponse createTariffTicket(String summary, String description);

    JiraIssueCreatedResponse createOtherTicket(String summary, String description);

    SupportTicketStatusResponse getTicketStatus(String jiraIssueKey, UUID ticketId);
}