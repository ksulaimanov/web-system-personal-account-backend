package kg.nurtelecom.web_system_personal_account.notification.service;

import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserTelegramRepository;
import org.springframework.stereotype.Service;

@Service
public class TelegramLinkService {
    private final AuthUserRepository authUserRepository;
    private final AuthUserTelegramRepository authUserTelegramRepository;

    public TelegramLinkService(AuthUserRepository authUserRepository, AuthUserTelegramRepository authUserTelegramRepository) {
        this.authUserRepository = authUserRepository;
        this.authUserTelegramRepository = authUserTelegramRepository;
    }

}
