package kg.nurtelecom.web_system_personal_account.common.exception;

public class RedisUnavailableException extends RuntimeException {
    public RedisUnavailableException() {
        super("temporarily_unavailable");
    }
}
