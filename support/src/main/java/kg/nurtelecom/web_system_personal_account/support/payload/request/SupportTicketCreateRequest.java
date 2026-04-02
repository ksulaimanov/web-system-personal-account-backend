package kg.nurtelecom.web_system_personal_account.support.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraFinanceTicketType;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraIssueType;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraTechTicketPriority;

public record SupportTicketCreateRequest(

        @NotBlank
        @Size(max = 255)
        String subject,

        @NotBlank
        @Size(max = 4000)
        String description,

        @NotNull
        JiraIssueType issueType,

        JiraFinanceTicketType financeType,

        JiraTechTicketPriority priority

) {
}
