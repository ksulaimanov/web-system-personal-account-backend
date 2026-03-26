package kg.nurtelecom.web_system_personal_account.common.exception;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;

public interface CodeAwareException {
    ErrorCode getCode();
}
