package kg.nurtelecom.web_system_personal_account.common.exception.support;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

import java.util.UUID;

public class SupportTicketNotFoundException extends RuntimeException implements CodeAwareException {

    public SupportTicketNotFoundException(UUID ticketId) {
        super("Ticket not found: " + ticketId);
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.NOT_FOUND;
    }
}

