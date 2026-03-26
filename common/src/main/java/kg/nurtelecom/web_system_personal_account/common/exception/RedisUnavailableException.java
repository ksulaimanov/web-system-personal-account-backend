package kg.nurtelecom.web_system_personal_account.common.exception;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;

public class RedisUnavailableException extends RuntimeException implements CodeAwareException {
    public RedisUnavailableException(String message,Throwable cause) {
        super(message, cause);
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.REDIS_UNAVAILABLE;
    }
}
