package kg.nurtelecom.web_system_personal_account.auth.repository;

import java.util.Optional;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthUserRepository extends JpaRepository<AuthUserEntity, UUID> {

    Optional<AuthUserEntity> findByPhone(String phone);

    boolean existsByPhone(String phone);

    Optional<AuthUserEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhoneAndPasswordHashIsNotNull(String phone);
}