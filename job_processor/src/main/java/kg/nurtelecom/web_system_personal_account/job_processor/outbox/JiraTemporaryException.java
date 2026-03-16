package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

public class JiraTemporaryException extends RuntimeException {

    public JiraTemporaryException(String message) {
        super(message);
    }

    public JiraTemporaryException(String message, Throwable cause) {
        super(message, cause);
    }
}
