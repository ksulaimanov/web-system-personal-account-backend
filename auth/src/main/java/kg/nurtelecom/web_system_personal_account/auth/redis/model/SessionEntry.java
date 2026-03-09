package kg.nurtelecom.web_system_personal_account.auth.redis.model;

import java.io.Serializable;
import java.util.UUID;

public class SessionEntry implements Serializable {

    private UUID userId;
    private String phone;
    private long createdAt;

    public SessionEntry() {
    }

    public SessionEntry(UUID userId, String phone, long createdAt) {
        this.userId = userId;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}