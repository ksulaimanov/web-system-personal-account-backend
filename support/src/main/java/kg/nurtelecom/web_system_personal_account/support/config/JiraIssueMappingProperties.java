package kg.nurtelecom.web_system_personal_account.support.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kg.nurtelecom.web_system_personal_account.support.enums.JiraIssueType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "jira.issue-mapping")
public class JiraIssueMappingProperties {

    @Valid
    @NotNull
    private IssueType issueType = new IssueType();

    public String resolveIssueTypeId(JiraIssueType jiraIssueType) {
        return switch (jiraIssueType) {
            case TECH -> issueType.getTech();
            case TARIFF -> issueType.getTariff();
            case FINANCE -> issueType.getFinance();
            case OTHER -> issueType.getOther();
        };
    }

    @Getter
    @Setter
    public static class IssueType {

        @NotBlank
        private String tech;

        @NotBlank
        private String tariff;

        @NotBlank
        private String finance;

        @NotBlank
        private String other;
    }
}
