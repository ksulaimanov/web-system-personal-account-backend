package kg.nurtelecom.web_system_personal_account.support.enums;

import lombok.Getter;

@Getter
public enum SupportTicketStatus {

    OPEN("Открыта"),
    IN_PROGRESS("В обработке"),
    RESOLVED("Решена"),
    CLOSED("Закрыта");

    private final String displayName;

    SupportTicketStatus(String displayName) {
        this.displayName = displayName;
    }
}