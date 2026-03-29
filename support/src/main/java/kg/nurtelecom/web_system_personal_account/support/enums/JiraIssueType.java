package kg.nurtelecom.web_system_personal_account.support.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum JiraIssueType {

    TECH("10003"),
    TARIFF("10006"),
    FINANCE("10004"),
    OTHER("10005");

    private final String id;
}
