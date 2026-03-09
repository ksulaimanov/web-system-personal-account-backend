package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserTelegramRepository;
import kg.nurtelecom.web_system_personal_account.auth.storage.SessionStorage;
import org.springframework.stereotype.Service;

@Service
public class AuthFlowService {
    private final AuthUserRepository userRepository;
    private final AuthUserTelegramRepository telegramRepository;
    private final OtpService otpService;
    private final AuthUserService userService;
    private final SessionStorage sessionStorage;

    public AuthFlowService(
            AuthUserRepository userRepository,
            AuthUserTelegramRepository telegramRepository,
            OtpService otpService,
            AuthUserService userService,
            SessionStorage sessionStorage
    ) {
        this.userRepository = userRepository;
        this.telegramRepository = telegramRepository;
        this.otpService = otpService;
        this.userService = userService;
        this.sessionStorage = sessionStorage;
    }
}
