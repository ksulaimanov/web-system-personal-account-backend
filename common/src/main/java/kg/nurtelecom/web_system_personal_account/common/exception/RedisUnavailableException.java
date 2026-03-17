package kg.nurtelecom.web_system_personal_account.common.exception;

public class RedisUnavailableException extends RuntimeException {
    public RedisUnavailableException(String message,Throwable cause) {
        super(message, cause);
    }
}
