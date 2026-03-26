package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class UserNotFoundException extends RuntimeException implements CodeAwareException {
    public UserNotFoundException(String phone) {
        super("User not found with phone: " + phone);
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.NOT_FOUND;
    }
}
