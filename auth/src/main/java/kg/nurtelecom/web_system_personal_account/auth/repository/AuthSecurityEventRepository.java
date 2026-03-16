package kg.nurtelecom.web_system_personal_account.auth.repository;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthSecurityEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuthSecurityEventRepository extends JpaRepository<AuthSecurityEventEntity, UUID> {
}
