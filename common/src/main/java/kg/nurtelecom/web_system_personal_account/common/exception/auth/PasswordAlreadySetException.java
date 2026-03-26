package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class PasswordAlreadySetException extends RuntimeException implements CodeAwareException {
    public PasswordAlreadySetException() {
        super();
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.PASSWORD_ALREADY_SET;
    }
}
