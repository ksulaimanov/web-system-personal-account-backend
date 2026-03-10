package kg.nurtelecom.web_system_personal_account.auth.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_telegram_links")
public class AuthUserTelegramEntity {
    @Id
    @Column(name = "user_id")
    private UUID userId;

    @MapsId
    @OneToOne
    @JoinColumn(name = "user_id")
    private AuthUserEntity user;

    @Column(name = "chat_id", unique = true)
    private Long chatId;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "linked_at", nullable = false)
    private OffsetDateTime linkedAt;

    public AuthUserTelegramEntity() {
    }

    public AuthUserTelegramEntity(long chatId, boolean isActive, OffsetDateTime linkedAt) {
        this.chatId = chatId;
        this.isActive = isActive;
        this.linkedAt = linkedAt;
    }

    public AuthUserEntity getUser() {
        return user;
    }

    public void setUser(AuthUserEntity user) {
        this.user = user;
    }

    public long getChatId() {
        return chatId;
    }

    public void setChatId(long chatId) {
        this.chatId = chatId;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public OffsetDateTime getLinkedAt() {
        return linkedAt;
    }

    public void setLinkedAt(OffsetDateTime linkedAt) {
        this.linkedAt = linkedAt;
    }
}
