package kg.nurtelecom.web_system_personal_account.auth.payload.response;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthStatus;

import java.util.UUID;

public class AuthResult  {

    private AuthStatus status;
    private String channel;
    private String sessionId;
    private UUID userId;
    private String reason;

    public AuthResult() {
    }

    public AuthResult(AuthStatus status) {
        this.status = status;
    }

    public AuthResult(AuthStatus status, String channel) {
        this.status = status;
        this.channel = channel;
    }

    public AuthResult(AuthStatus status, String reason, boolean failed) {
        this.status = status;
        this.reason = reason;
    }

    public AuthResult(AuthStatus status, String sessionId, UUID userId) {
        this.status = status;
        this.sessionId = sessionId;
        this.userId = userId;
    }

    public AuthStatus getStatus() {
        return status;
    }

    public void setStatus(AuthStatus status) {
        this.status = status;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
