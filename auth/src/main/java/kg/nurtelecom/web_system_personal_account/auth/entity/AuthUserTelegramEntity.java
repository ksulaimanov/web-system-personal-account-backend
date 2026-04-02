package kg.nurtelecom.web_system_personal_account.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    @JoinColumn(name = "user_id")
    private AuthUserEntity user;

    @Column(name = "chat_id")
    private Long chatId;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "linked_at")
    private OffsetDateTime linkedAt;
}

