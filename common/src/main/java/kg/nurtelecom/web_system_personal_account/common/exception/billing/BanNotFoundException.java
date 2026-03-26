package kg.nurtelecom.web_system_personal_account.common.exception.billing;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class BanNotFoundException extends RuntimeException implements CodeAwareException {
    public BanNotFoundException(String message) {
        super(message);
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.BAN_NOT_FOUND;
    }
}
