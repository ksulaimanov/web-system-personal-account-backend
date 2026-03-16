package kg.nurtelecom.web_system_personal_account.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "user_telegram_links")
@Getter
@Setter
@NoArgsConstructor
public class AuthUserTelegramEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private AuthUserEntity user;

    @Column(name = "chat_id", unique = true)
    private Long chatId;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "linked_at", nullable = false)
    private OffsetDateTime linkedAt;
}

