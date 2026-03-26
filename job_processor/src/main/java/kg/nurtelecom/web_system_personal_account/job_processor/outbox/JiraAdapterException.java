package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

public class JiraAdapterException extends RuntimeException implements PermanentOutboxFailure {

    public JiraAdapterException(String message) {
        super(message);
    }

    public JiraAdapterException(String message, Throwable cause) {
        super(message, cause);
    }
}
