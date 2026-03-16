package kg.nurtelecom.web_system_personal_account.auth.enums;

public enum AuthEventType {
    PHONE_ENTERED,

    OTP_SENT,
    OTP_VERIFIED,
    OTP_FAILED,
    OTP_EXPIRED,

    LOGIN_SUCCESS,
    LOGIN_FAILED,
    LOGOUT,

    PASSWORD_LOGIN_ATTEMPT,
    PASSWORD_INVALID,
    PASSWORD_CHANGED,

    USER_CREATED,
    EMAIL_ADDED,
    EMAIL_CHANGED
}
