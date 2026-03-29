package kg.nurtelecom.web_system_personal_account.common.exception.jira;

import lombok.Getter;

@Getter
public class JiraHttpClientException extends RuntimeException {

    private final boolean permanent;

    public JiraHttpClientException(String message, boolean permanent) {
        super(message);
        this.permanent = permanent;
    }

    public JiraHttpClientException(String message, Throwable cause, boolean permanent) {
        super(message, cause);
        this.permanent = permanent;
    }

}
