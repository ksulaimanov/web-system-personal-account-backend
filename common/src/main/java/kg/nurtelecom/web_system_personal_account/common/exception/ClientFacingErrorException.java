package kg.nurtelecom.web_system_personal_account.common.exception;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;

public class ClientFacingErrorException extends RuntimeException implements CodeAwareException {

    private final ErrorCode errorCode;

    public ClientFacingErrorException(ErrorCode errorCodeValue, String clientMessage) {
        super(clientMessage);
        this.errorCode = errorCodeValue;
    }

    public ClientFacingErrorException(ErrorCode errorCodeValue, String clientMessage, Throwable cause) {
        super(clientMessage, cause);
        this.errorCode = errorCodeValue;
    }

    @Override
    public ErrorCode getCode() {
        return errorCode;
    }
}
