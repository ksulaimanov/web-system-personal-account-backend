package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

public class JiraPermanentException extends RuntimeException {

    public JiraPermanentException(String message) {
        super(message);
    }

    public JiraPermanentException(String message, Throwable cause) {
        super(message, cause);
    }
}
