package kg.nurtelecom.web_system_personal_account.auth.entity;

import jakarta.persistence.*;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthEventType;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "auth_security_events")
public class AuthSecurityEvent {
    @Id
    @UuidGenerator
    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type")
    private AuthEventType eventType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AuthUser user;

    @Column(name = "auth_method", length = 32)
    private String authMethod;

    @Column(name = "is_success")
    private boolean isSuccess;

    @Column(name = "fail_reason", length = 64)
    private String failReason;

    @Column(name = "meta", columnDefinition = "jsonb")
    private String meta;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public AuthSecurityEvent() {
    }

    public AuthSecurityEvent(
            UUID eventId,
            AuthEventType eventType,
            AuthUser user,
            String authMethod,
            boolean isSuccess,
            String failReason,
            String meta,
            String ipAddress,
            String userAgent,
            OffsetDateTime createdAt
    ) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.user = user;
        this.authMethod = authMethod;
        this.isSuccess = isSuccess;
        this.failReason = failReason;
        this.meta = meta;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.createdAt = createdAt;
    }

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public AuthEventType getEventType() {
        return eventType;
    }

    public void setEventType(AuthEventType eventType) {
        this.eventType = eventType;
    }

    public AuthUser getUser() {
        return user;
    }

    public void setUser(AuthUser user) {
        this.user = user;
    }

    public String getAuthMethod() {
        return authMethod;
    }

    public void setAuthMethod(String authMethod) {
        this.authMethod = authMethod;
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public void setSuccess(boolean success) {
        isSuccess = success;
    }

    public String getFailReason() {
        return failReason;
    }

    public void setFailReason(String failReason) {
        this.failReason = failReason;
    }

    public String getMeta() {
        return meta;
    }

    public void setMeta(String meta) {
        this.meta = meta;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
