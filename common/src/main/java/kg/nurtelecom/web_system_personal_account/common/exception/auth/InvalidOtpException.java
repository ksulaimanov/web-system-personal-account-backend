package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class InvalidOtpException extends RuntimeException implements CodeAwareException {

    public InvalidOtpException() {
        super(ErrorCode.INVALID_OTP.getMessage());
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.INVALID_OTP;
    }
}
