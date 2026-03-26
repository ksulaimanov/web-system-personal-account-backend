package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class InvalidPasswordException extends RuntimeException implements CodeAwareException {
    public InvalidPasswordException() {
        super();
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.INVALID_PASSWORD;
    }
}
