package kg.nurtelecom.web_system_personal_account.auth.repository;

import kg.nurtelecom.web_system_personal_account.auth.entity.TelegramEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AuthUserTelegramRepository extends JpaRepository<TelegramEntity, UUID> {
    Optional<TelegramEntity> findByUserId(UUID id);
}
