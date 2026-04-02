package kg.nurtelecom.web_system_personal_account.support.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum JiraTechTicketPriority {

    HIGH("2"),
    MEDIUM("3"),
    LOW("4");

    private final String priority;
}
