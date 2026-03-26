package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class EmailRequiredException extends RuntimeException implements CodeAwareException {
    public EmailRequiredException() {
        super();
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.EMAIL_REQUIRED;
    }
}
