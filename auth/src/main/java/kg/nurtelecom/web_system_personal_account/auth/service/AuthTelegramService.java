package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserTelegramRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthTelegramService {

    private final AuthUserTelegramRepository repository;

    public AuthTelegramService(AuthUserTelegramRepository repository) {
        this.repository = repository;
    }

    public AuthUserTelegramEntity getActiveByUserId(UUID id) {
        return repository.findByUserId(id)
                .filter(AuthUserTelegramEntity::isActive)
                .orElse(null);
    }
}
