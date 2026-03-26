package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class EmailAlreadyUsedException extends RuntimeException implements CodeAwareException {
    public EmailAlreadyUsedException() {
        super();
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.EMAIL_ALREADY_USED;
    }
}
