package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthUserService {

    private final AuthUserRepository repository;
    private final PasswordService passwordService;

    public AuthUserService(AuthUserRepository repository, PasswordService passwordService) {
        this.repository = repository;
        this.passwordService = passwordService;
    }

    public AuthUserEntity createAuthUser(String phone, String email) {
        AuthUserEntity authUserEntity = new AuthUserEntity();
        authUserEntity.setPhone(phone);
        authUserEntity.setEmail(email);

        repository.save(authUserEntity);
        return authUserEntity;
    }
}
