package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class EmailNotBelongsToUserException extends RuntimeException implements CodeAwareException {
    public EmailNotBelongsToUserException(String message) {
        super(message);
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.EMAIL_NOT_BELONGS_TO_USER;
    }
}
