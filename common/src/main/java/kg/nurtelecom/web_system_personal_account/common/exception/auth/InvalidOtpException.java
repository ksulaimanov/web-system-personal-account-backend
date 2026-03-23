package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;

public class InvalidOtpException extends RuntimeException {

    private final ErrorCode errorCode = ErrorCode.INVALID_OTP;

    public InvalidOtpException() {
        super(ErrorCode.INVALID_OTP.getMessage());
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
