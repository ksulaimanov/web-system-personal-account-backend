package kg.nurtelecom.web_system_personal_account.common.exception;

import lombok.Getter;

@Getter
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

}