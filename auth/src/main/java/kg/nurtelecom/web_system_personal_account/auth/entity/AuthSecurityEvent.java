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
}
