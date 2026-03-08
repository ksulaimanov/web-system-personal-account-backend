package kg.nurtelecom.web_system_personal_account.auth.redis.model;

import java.io.Serializable;

public class OtpEntry implements Serializable {

    private String code;
    private int attempts;
    private long createdAt;

    public OtpEntry() {
    }

    public OtpEntry(String code, int attempts, long createdAt) {
        this.code = code;
        this.attempts = attempts;
        this.createdAt = createdAt;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
