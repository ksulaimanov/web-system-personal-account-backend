package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class OtpExpiredException extends RuntimeException implements CodeAwareException {
    public OtpExpiredException(String message) {
        super(message);
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.OTP_EXPIRED;
    }
}
