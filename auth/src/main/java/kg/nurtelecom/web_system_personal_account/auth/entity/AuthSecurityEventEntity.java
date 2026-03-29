package kg.nurtelecom.web_system_personal_account.auth.entity;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthEventType;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthMethod;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "auth_security_events")
@Getter
@Setter
@NoArgsConstructor
public class AuthSecurityEventEntity {
    @Id
    @UuidGenerator
    @Column(name = "event_id")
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

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @PrePersist
    protected void setCreatedAt() {
        this.createdAt = OffsetDateTime.now();
    }
}
