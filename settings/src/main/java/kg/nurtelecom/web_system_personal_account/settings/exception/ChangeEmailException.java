package kg.nurtelecom.web_system_personal_account.settings.exception;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;
import kg.nurtelecom.web_system_personal_account.settings.enums.ChangeEmailErrorCode;

public class ChangeEmailException extends RuntimeException implements CodeAwareException {

    private final ChangeEmailErrorCode changeEmailErrorCode;

    public ChangeEmailException(ChangeEmailErrorCode code) {
        super(code.getMessage());
        this.changeEmailErrorCode = code;
    }

    @Override
    public ErrorCode getCode() {
        return changeEmailErrorCode.getErrorCode();
    }

    public String getCustomMessage() {
        return changeEmailErrorCode.getMessage();
    }
}

