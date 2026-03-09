package kg.nurtelecom.web_system_personal_account.auth.service;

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
}
