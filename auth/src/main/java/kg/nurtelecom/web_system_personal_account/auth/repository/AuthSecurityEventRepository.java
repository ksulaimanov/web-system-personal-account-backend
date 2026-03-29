package kg.nurtelecom.web_system_personal_account.auth.repository;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthSecurityEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthSecurityEventRepository extends JpaRepository<AuthSecurityEventEntity, UUID> {
}
