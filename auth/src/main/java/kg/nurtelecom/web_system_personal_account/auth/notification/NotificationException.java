package kg.nurtelecom.web_system_personal_account.auth.notification;

public class NotificationException extends RuntimeException {

    private final NotificationErrorCode errorCode;
    private final String traceId;

    public NotificationException(NotificationErrorCode errorCode, String message, String traceId) {
        super(message);
        this.errorCode = errorCode;
        this.traceId = traceId;
    }

    public NotificationException(NotificationErrorCode errorCode, String message, String traceId, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.traceId = traceId;
    }

    public NotificationErrorCode getErrorCode() {
        return errorCode;
    }

    public String getTraceId() {
        return traceId;
    }
}