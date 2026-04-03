package kg.nurtelecom.web_system_personal_account.common.error;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    BAD_REQUEST(HttpStatus.BAD_REQUEST, "Bad request"),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Validation failed"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),

    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"),
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Service temporarily unavailable"),
    BAD_GATEWAY(HttpStatus.BAD_GATEWAY, "External service error"),
    CONFLICT(HttpStatus.CONFLICT, "Conflict"),

    INVALID_PHONE(HttpStatus.BAD_REQUEST, "Invalid phone number"),
    INVALID_PASSWORD(HttpStatus.UNAUTHORIZED, "Invalid password"),
    INVALID_OTP(HttpStatus.BAD_REQUEST, "Invalid verification code"),
    OTP_EXPIRED(HttpStatus.BAD_REQUEST, "Verification code has expired"),
    OTP_BLOCKED(HttpStatus.BAD_REQUEST, "Verification code is blocked"),
    TOO_MANY_ATTEMPTS(HttpStatus.BAD_REQUEST, "Too many attempts. Please try again later"),
    EMAIL_ALREADY_USED(HttpStatus.BAD_REQUEST, "Email is already in use"),
    EMAIL_NOT_BELONGS_TO_USER(HttpStatus.BAD_REQUEST, "The email address doesn't belong to the user"),
    EMAIL_REQUIRED(HttpStatus.BAD_REQUEST, "Email is required"),
    TELEGRAM_NOT_LINKED(HttpStatus.BAD_REQUEST, "Telegram account is not linked"),
    PASSWORD_ALREADY_SET(HttpStatus.BAD_REQUEST, "Password is already set"),
    BAN_NOT_FOUND(HttpStatus.NOT_FOUND, "Ban Not Found"),
    REDIS_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Redis unavailable"),
    TICKET_NOT_FOUND(HttpStatus.NOT_FOUND, "Ticket not found"),
    JIRA_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Jira unavailable"),
    BILLING_DATA_NOT_FOUND(HttpStatus.NOT_FOUND, "Данные в биллинге не найдены");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public String getCode() {
        return name().toLowerCase();
    }
}