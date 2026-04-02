package kg.nurtelecom.web_system_personal_account.common.exception.jira;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.CodeAwareException;
import lombok.Getter;

@Getter
public class JiraHttpClientException extends RuntimeException implements CodeAwareException {

    public JiraHttpClientException(String message) {
        super(message);
    }

    public JiraHttpClientException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public ErrorCode getCode() {
        return ErrorCode.JIRA_UNAVAILABLE;
    }
}