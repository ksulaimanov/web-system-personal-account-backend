package kg.nurtelecom.web_system_personal_account.auth.redis.model;

import java.io.Serializable;

public class SessionEntry implements Serializable {

    private String userId;
    private String phone;
    private long createdAt;

    public SessionEntry() {
    }

    public SessionEntry(String userId, String phone, long createdAt) {
        this.userId = userId;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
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