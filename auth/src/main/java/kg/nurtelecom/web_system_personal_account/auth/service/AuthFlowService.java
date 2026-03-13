package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthStatus;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.telegram.TelegramLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthFlowService {

    private final NormalizePhoneService normalizePhoneService;
    private final OtpService otpService;
    private final AuthUserService userService;
    private final TelegramLinkService telegramService;
    private final SessionService sessionService;

    public AuthResult startAuth(String phone) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        AuthUserEntity userEntity = userService.findUserByPhone(normalizedPhone).orElse(null);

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
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        if (email == null || email.isBlank()) {
            return new AuthResult(AuthStatus.FAILED, "email_required", true);
        }

        otpService.generateOtp(normalizedPhone, "email");

        return new AuthResult(AuthStatus.NEED_OTP, "email");
    }

    public AuthResult sendOtpToTelegram(String phone) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);
        AuthUserTelegramEntity telegramEntity = telegramService.getActiveByUserId(userEntity.getId());

        if (telegramEntity == null) {
            return new AuthResult(AuthStatus.FAILED, "telegram_is_not_linked", true);
        }

        otpService.generateOtp(normalizedPhone, "telegram");

        return new AuthResult(AuthStatus.NEED_OTP, "telegram");
    }

    public AuthResult verifyOtp(String phone, String channel, String otp, String email) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        boolean isOtpValid = otpService.validateOtp(normalizedPhone, channel, otp);

        if (!isOtpValid) {
            return new AuthResult(AuthStatus.FAILED, "invalid_otp", true);
        }

        AuthUserEntity userEntity = userService.findUserByPhone(normalizedPhone).orElse(null);

        if (userEntity == null) {
            if ("email".equals(channel) && (email == null || email.isBlank())) {
                return new AuthResult(AuthStatus.FAILED, "email_required", true);
            }

            userEntity = userService.createUser(normalizedPhone, email);
        }

        String sessionId = sessionService.createSession(
                userEntity.getId(),
                userEntity.getPhone()
        );

        return new AuthResult(AuthStatus.SUCCESS, sessionId, userEntity.getId());
    }

    public AuthResult setPassword(String phone, String password) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        userService.setUserPassword(userEntity, password);

        String sessionId = sessionService.createSession(
                userEntity.getId(),
                userEntity.getPhone()
        );

        return new AuthResult(AuthStatus.SUCCESS, sessionId, userEntity.getId());
    }

    public AuthResult changePassword(String phone, String oldPassword, String newPassword) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        boolean isChanged = userService.changeUserPassword(userEntity, oldPassword, newPassword);

        if (!isChanged) {
            return new AuthResult(AuthStatus.FAILED, "invalid_password", true);
        }

        return new AuthResult(AuthStatus.SUCCESS);
    }

    public AuthResult verifyPassword(String phone, String password) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        boolean isValid = userService.verifyUserPassword(userEntity, password);

        if (!isValid) {
            return new AuthResult(AuthStatus.FAILED, "invalid_password", true);
        }

        String sessionId = sessionService.createSession(userEntity.getId(), userEntity.getPhone());

        return new AuthResult(AuthStatus.SUCCESS, sessionId, userEntity.getId());
    }

    private AuthResult invalidPhone() {
        return new AuthResult(AuthStatus.FAILED, "not_nurtelecom_code", true);
    }
}