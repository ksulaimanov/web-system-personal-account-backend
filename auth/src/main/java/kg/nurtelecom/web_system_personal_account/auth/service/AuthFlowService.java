package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthStatus;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserTelegramRepository;
import kg.nurtelecom.web_system_personal_account.auth.storage.SessionStorage;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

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

    public AuthResult startAuth(String phone) {
        Optional<AuthUserEntity> authUserOptional = userRepository.findByPhone(phone);

        if (authUserOptional.isEmpty()) {
            return new AuthResult(AuthStatus.NEED_EMAIL);
        }

        AuthUserEntity authUser = authUserOptional.get();
        Optional<AuthUserTelegramEntity> telegramEntity = telegramRepository.findByUserId(authUser.getId());

        if (telegramEntity.isPresent() && telegramEntity.get().isActive()) {
            otpService.generateOtp(phone, "telegram");
            return new AuthResult(AuthStatus.NEED_OTP, "telegram");
        }

        if (authUser.getPasswordHash() != null) {
            return new AuthResult(AuthStatus.SELECT_METHOD);
        }

        otpService.generateOtp(phone, "email");
        return new AuthResult(AuthStatus.NEED_OTP, "email");
    }

    public AuthResult sendOtpToEmail(String phone, String email) {
        otpService.generateOtp(phone, "email");
        return new AuthResult(AuthStatus.NEED_OTP, "email");
    }

    public AuthResult verifyOtp(String phone, String channel, String otp, String email) {
        boolean isOtpValid = otpService.validateOtp(phone, channel, otp);

        if (!isOtpValid) {
            return new AuthResult(AuthStatus.FAILED, "invalid_otp", true);
        }

        Optional<AuthUserEntity> userOptional = userRepository.findByPhone(phone);

        AuthUserEntity authUser;
        if (userOptional.isEmpty()) {
            authUser = userService.createUser(phone, email);
        } else {
            authUser = userOptional.get();
        }

        String sessionId = createSession(authUser.getId(), authUser.getPhone());
        otpService.deleteOtp(phone, channel);

        return new AuthResult(AuthStatus.SUCCESS, sessionId, authUser.getId());
    }

    public AuthResult verifyPassword(String phone, String password) {
        boolean isValid = userService.verifyUserPassword(phone, password);

        if (!isValid) {
            return new AuthResult(AuthStatus.FAILED, "invalid_password", true);
        }

        AuthUserEntity user = userRepository.findByPhone(phone).orElseThrow();
        String sessionId = createSession(user.getId(), user.getPhone());

        return new AuthResult(AuthStatus.SUCCESS, sessionId, user.getId());
    }

    private String createSession(UUID userId, String phone) {
        String sessionId = UUID.randomUUID().toString();
        SessionEntry session = new SessionEntry(
                userId,
                phone,
                System.currentTimeMillis()
        );

        sessionStorage.saveSession(sessionId, session);
        return sessionId;
    }
}
