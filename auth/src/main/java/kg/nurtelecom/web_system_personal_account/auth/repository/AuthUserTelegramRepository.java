package kg.nurtelecom.web_system_personal_account.auth.repository;

import java.util.Optional;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthUserTelegramRepository extends JpaRepository<AuthUserTelegramEntity, UUID> {
    Optional<AuthUserTelegramEntity> findByUserId(UUID id);
}
