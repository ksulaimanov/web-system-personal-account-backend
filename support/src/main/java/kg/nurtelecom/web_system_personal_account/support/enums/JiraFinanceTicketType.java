package kg.nurtelecom.web_system_personal_account.support.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum JiraFinanceTicketType {

    REFUND("Возврат средств"),
    DEBIT_ERROR("Ошибка списания"),
    BILL_QUESTION("Вопросы по счету");

    private final String financeTicketType;
}
