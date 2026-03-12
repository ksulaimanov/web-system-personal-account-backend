package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.common.exception.UserNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthUserService {

    private final AuthUserRepository repository;
    private final PasswordService passwordService;

    public AuthUserService(AuthUserRepository repository, PasswordService passwordService) {
        this.repository = repository;
        this.passwordService = passwordService;
    }

    public Optional<AuthUserEntity> findUserByPhone(String phone) {
        return repository.findByPhone(phone);
    }

    public AuthUserEntity getUserByPhone(String phone) {
        return repository.findByPhone(phone)
                .orElseThrow(() -> new UserNotFoundException(phone));
    }

    public AuthUserEntity createUser(String phone, String email) {
        AuthUserEntity authUserEntity = new AuthUserEntity();
        authUserEntity.setPhone(phone);
        authUserEntity.setEmail(email);

        repository.save(authUserEntity);
        return authUserEntity;
    }

    public void setUserPassword(String phone, String password) {
        AuthUserEntity authUserEntity = repository.findByPhone(phone)
                .orElseThrow(() -> new UserNotFoundException(phone));

        String userPasswordHash = passwordService.generatePasswordHash(password);
        authUserEntity.setPasswordHash(userPasswordHash);

        repository.save(authUserEntity);
    }

    public boolean verifyUserPassword(String phone, String password) {
        AuthUserEntity authUserEntity = repository.findByPhone(phone)
                .orElseThrow(() -> new UserNotFoundException(phone));

        if (authUserEntity.getPasswordHash() == null) {
            return false;
        }

        return passwordService.verifyPasswordHash(
                password,
                authUserEntity.getPasswordHash()
        );
    }
}
