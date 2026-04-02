package kg.nurtelecom.web_system_personal_account.common.exception.jira;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class TicketNotFoundException extends RuntimeException implements CodeAwareException {
    public TicketNotFoundException(String message) {
        super(message);
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.TICKET_NOT_FOUND;
    }
}
