package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class OtpBlockedException extends RuntimeException implements CodeAwareException {
    public OtpBlockedException(String message) {
        super(message);
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.OTP_BLOCKED;
    }
}
