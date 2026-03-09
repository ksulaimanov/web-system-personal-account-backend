package kg.nurtelecom.web_system_personal_account.auth.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "auth_users")
public class AuthUserEntity {
    @Id
    @UuidGenerator
    @Column(name = "user_id", nullable = false)
    private UUID id;

    @Column(name = "phone", unique = true, length = 13)
    private String phone;

    @Column(name = "email")
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "is_email_verified")
    private boolean isEmailVerified;

    @Column(name = "billing_account_id")
    private String billingAccountId;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    public AuthUserEntity() {
    }

    public AuthUserEntity(
            String phone,
            String email,
            String passwordHash,
            boolean isEmailVerified,
            String billingAccountId,
            OffsetDateTime updatedAt
    ) {
        this.phone = phone;
        this.email = email;
        this.passwordHash = passwordHash;
        this.isEmailVerified = isEmailVerified;
        this.billingAccountId = billingAccountId;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean isEmailVerified() {
        return isEmailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        isEmailVerified = emailVerified;
    }

    public String getBillingAccountId() {
        return billingAccountId;
    }

    public void setBillingAccountId(String billingAccountId) {
        this.billingAccountId = billingAccountId;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    @PrePersist
    protected void onCreateAt() {
        this.createdAt = OffsetDateTime.now();
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
