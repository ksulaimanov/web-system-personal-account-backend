package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthStatus;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import org.springframework.stereotype.Service;

@Service
public class AuthFlowService {

    private final AuthTelegramService telegramService;
    private final OtpService otpService;
    private final AuthUserService userService;
    private final SessionService sessionService;

    public AuthFlowService(
            AuthTelegramService telegramService,
            OtpService otpService,
            AuthUserService userService,
            SessionService sessionService
    ) {
        this.telegramService = telegramService;
        this.otpService = otpService;
        this.userService = userService;
        this.sessionService = sessionService;
    }

    public AuthResult startAuth(String phone) {
        AuthUserEntity userEntity = userService.findUserByPhone(phone).orElse(null);

        if (userEntity == null) {
            return new AuthResult(AuthStatus.NEED_EMAIL);
        }

        AuthUserTelegramEntity telegramEntity = telegramService.getActiveByUserId(userEntity.getId());

        if (telegramEntity != null) {
            return new AuthResult(AuthStatus.NEED_OTP, "telegram");
        }

        if (userEntity.getPasswordHash() != null) {
            return new AuthResult(AuthStatus.SELECT_METHOD);
        }

        return new AuthResult(AuthStatus.NEED_EMAIL, "email");
    }

    public AuthResult sendOtpToEmail(String phone, String email) {
        if (email == null || email.isBlank()) {
            return new AuthResult(AuthStatus.FAILED, "email_required", true);
        }

        otpService.generateOtp(phone, "email");

        return new AuthResult(AuthStatus.NEED_OTP, "email");
    }

    public AuthResult sendOtpToTelegram(String phone, String telegram) {
        AuthUserEntity userEntity = userService.getUserByPhone(phone);
        AuthUserTelegramEntity telegramEntity = telegramService.getActiveByUserId(userEntity.getId());

        if (telegramEntity == null) {
            return new AuthResult(AuthStatus.FAILED, "telegram_is_not_linked", true);
        }

        otpService.generateOtp(phone, "telegram");

        return new AuthResult(AuthStatus.NEED_OTP, "telegram");
    }

    public AuthResult verifyOtp(String phone, String channel, String otp, String email) {
        boolean isOtpValid = otpService.validateOtp(phone, channel, otp);

        if (!isOtpValid) {
            return new AuthResult(AuthStatus.FAILED, "invalid_otp", true);
        }

        AuthUserEntity userEntity = userService.findUserByPhone(phone).orElse(null);

        if (userEntity == null) {
            if ("email".equals(channel) && (email == null || email.isBlank())) {
                return new AuthResult(AuthStatus.FAILED, "email_required", true);
            }

            userEntity = userService.createUser(phone, email);
        }

        String sessionId = sessionService.createSession(
                userEntity.getId(),
                userEntity.getPhone()
        );

        return new AuthResult(AuthStatus.SUCCESS, sessionId, userEntity.getId());
    }

    public AuthResult setPassword(String phone, String password) {
        AuthUserEntity userEntity = userService.getUserByPhone(phone);

        userService.setUserPassword(userEntity, password);

        String sessionId = sessionService.createSession(
                userEntity.getId(),
                userEntity.getPhone()
        );

        return new AuthResult(AuthStatus.SUCCESS, sessionId, userEntity.getId());
    }

    public AuthResult changePassword(String phone, String oldPassword, String newPassword) {
        AuthUserEntity userEntity = userService.getUserByPhone(phone);

        boolean isChanged = userService.changeUserPassword(userEntity, oldPassword, newPassword);

        if (!isChanged) {
            return new AuthResult(AuthStatus.FAILED, "invalid_password", true);
        }

        return new AuthResult(AuthStatus.SUCCESS);
    }

    public AuthResult verifyPassword(String phone, String password) {
        AuthUserEntity userEntity = userService.getUserByPhone(phone);

        boolean isValid = userService.verifyUserPassword(userEntity, password);

        if (!isValid) {
            return new AuthResult(AuthStatus.FAILED, "invalid_password", true);
        }

        String sessionId = sessionService.createSession(userEntity.getId(), userEntity.getPhone());

        return new AuthResult(AuthStatus.SUCCESS, sessionId, userEntity.getId());
    }
}