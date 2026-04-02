package kg.nurtelecom.web_system_personal_account.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "auth_users")
@Getter
@Setter
@NoArgsConstructor
public class AuthUserEntity {
    @Id
    @UuidGenerator
    @Column(name = "user_id")
    private UUID id;

    @Column(name = "phone", length = 13)
    private String phone;

    @Column(name = "email")
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "is_email_verified")
    private boolean isEmailVerified;

    @Column(name = "billing_account_id")
    private String billingAccountId;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void setCreatedAt() {
        this.createdAt = OffsetDateTime.now();
    }
}
