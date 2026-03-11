package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

public class PermanentOutboxException extends RuntimeException{

    public PermanentOutboxException(String message) {
        super(message);
    }

    public PermanentOutboxException(String message, Throwable cause) {
        super(message, cause);
    }
}
