package kg.nurtelecom.web_system_personal_account.common.exception.auth;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;

public class TelegramNotLinkedException extends RuntimeException implements CodeAwareException {
    public TelegramNotLinkedException() {
        super();
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.TELEGRAM_NOT_LINKED;
    }
}
