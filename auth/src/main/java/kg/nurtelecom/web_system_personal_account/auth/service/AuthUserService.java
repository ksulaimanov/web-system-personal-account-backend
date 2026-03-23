package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.UserNotFoundException;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BanNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

import static kg.nurtelecom.web_system_personal_account.auth.service.PhoneNormalizer.normalizeBan;

@Service
@RequiredArgsConstructor
public class AuthUserService {

    private final AuthUserRepository repository;
    private final PasswordService passwordService;

    public Optional<AuthUserEntity> findUserByPhone(String phone) {
        return repository.findByPhone(phone);
    }

    public AuthUserEntity getUserByPhone(String phone) {
        return repository.findByPhone(phone)
                .orElseThrow(() -> new UserNotFoundException(phone));
    }

    public String getBanByUserId(UUID userId) {
        return repository.findById(userId)
                .map(AuthUserEntity::getBillingAccountId)
                .filter(ban -> ban != null && !ban.isBlank())
                .orElseThrow(() -> new BanNotFoundException("BAN not found for userId=" + userId));
    }

    public Optional<AuthUserEntity> findUserByEmail(String email) {
        return repository.findByEmail(email);
    }

    public AuthUserEntity createUser(String phone, String email, String ban) {
        AuthUserEntity authUserEntity = new AuthUserEntity();
        authUserEntity.setPhone(phone);
        authUserEntity.setEmail(email.trim().toLowerCase());
        authUserEntity.setEmailVerified(true);
        authUserEntity.setBillingAccountId(ban);

        repository.save(authUserEntity);
        return authUserEntity;
    }

    public void setUserPassword(AuthUserEntity userEntity, String password) {
        String userPasswordHash = passwordService.generatePasswordHash(password);
        userEntity.setPasswordHash(userPasswordHash);

        repository.save(userEntity);
    }

    public boolean changeUserPassword(AuthUserEntity userEntity, String oldPassword, String newPassword) {
        String currentPasswordHash = userEntity.getPasswordHash();

        if (currentPasswordHash == null) {
            return false;
        }

        if (!passwordService.verifyPasswordHash(oldPassword, currentPasswordHash)) {
            return false;
        }

        if (passwordService.verifyPasswordHash(newPassword, currentPasswordHash)) {
            return false;
        }

        String newPasswordHash = passwordService.generatePasswordHash(newPassword);
        userEntity.setPasswordHash(newPasswordHash);
        repository.save(userEntity);

        return true;
    }

    public boolean verifyUserPassword(AuthUserEntity userEntity, String password) {
        if (userEntity.getPasswordHash() == null) {
            return false;
        }

        return passwordService.verifyPasswordHash(
                password,
                userEntity.getPasswordHash()
        );
    }
}
