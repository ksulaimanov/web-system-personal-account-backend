package kg.nurtelecom.web_system_personal_account.auth.entity;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthEventType;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthMethod;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "auth_security_events")
@Getter
@Setter
@NoArgsConstructor
public class AuthSecurityEventEntity {
    @Id
    @UuidGenerator
    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type")
    private AuthEventType eventType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AuthUserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(name = "auth_method")
    private AuthMethod authMethod;

    @Column(name = "is_success")
    private boolean isSuccess;

    @Column(name = "fail_reason", length = 64)
    private String failReason;

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> meta;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreateAt() {
        this.createdAt = OffsetDateTime.now();
    }
}
