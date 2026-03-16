package kg.nurtelecom.web_system_personal_account.auth.enums;

public enum AuthReason {
    EMAIL_REQUIRED,
    EMAIL_ALREADY_USED,
    TELEGRAM_IS_NOT_LINKED,
    INVALID_OTP,
    OTP_EXPIRED,
    INVALID_PASSWORD,
    PASSWORD_ALREADY_SETTED,
    NOT_NURTELECOM_CODE,
    TOO_MANY_ATTEMPTS
}
