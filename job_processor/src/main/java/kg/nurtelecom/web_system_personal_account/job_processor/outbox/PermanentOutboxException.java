package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

public class PermanentOutboxException extends RuntimeException implements PermanentOutboxFailure {

    public PermanentOutboxException(String message) {
        super(message);
    }

    public PermanentOutboxException(String message, Throwable cause) {
        super(message, cause);
    }
}
