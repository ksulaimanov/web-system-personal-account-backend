package kg.nurtelecom.web_system_personal_account.settings.enums;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;


@Getter
@RequiredArgsConstructor
public enum ChangeEmailErrorCode {

    UNAUTHORIZED(ErrorCode.INVALID_PASSWORD, "Неверный пароль"),
    EMAIL_ALREADY_USED(ErrorCode.EMAIL_ALREADY_USED, "Этот email уже используется"),
    INVALID_OTP(ErrorCode.INVALID_OTP, "Неверный OTP-код"),
    OTP_EXPIRED(ErrorCode.OTP_EXPIRED, "OTP-код истёк"),
    TOO_MANY_ATTEMPTS(ErrorCode.TOO_MANY_ATTEMPTS, "Превышено количество попыток");

    private final ErrorCode errorCode;
    private final String message;

}
