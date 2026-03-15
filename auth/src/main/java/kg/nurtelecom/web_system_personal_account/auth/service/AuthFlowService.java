package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthReason;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthStatus;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.OtpValidationResult;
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
            return AuthResult.builder()
                    .status(AuthStatus.NEED_EMAIL)
                    .build();
        }

        AuthUserTelegramEntity telegramEntity = telegramService.getActiveByUserId(userEntity.getId());

        if (telegramEntity != null) {
            return AuthResult.builder()
                    .status(AuthStatus.NEED_OTP)
                    .channel(AuthChannel.TELEGRAM)
                    .build();
        }

        if (userEntity.getPasswordHash() != null) {
            return AuthResult.builder()
                    .status(AuthStatus.SELECT_METHOD)
                    .build();
        }

        return AuthResult.builder()
                .status(AuthStatus.NEED_EMAIL)
                .channel(AuthChannel.EMAIL)
                .build();
    }

    public AuthResult sendOtpToEmail(String phone, String email) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        if (email == null || email.isBlank()) {
            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(AuthReason.EMAIL_REQUIRED)
                    .build();
        }

        email = email.trim().toLowerCase();

        AuthUserEntity emailOwner = userService.findUserByEmail(email).orElse(null);

        if (emailOwner != null && !emailOwner.getPhone().equals(normalizedPhone)) {
            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(AuthReason.EMAIL_ALREADY_USED)
                    .build();
        }

        otpService.generateOtp(email, AuthChannel.EMAIL);

        return AuthResult.builder()
                .status(AuthStatus.NEED_OTP)
                .channel(AuthChannel.EMAIL)
                .build();
    }

    public AuthResult sendOtpToTelegram(String phone) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);
        AuthUserTelegramEntity telegramEntity = telegramService.getActiveByUserId(userEntity.getId());

        if (telegramEntity == null) {
            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(AuthReason.TELEGRAM_IS_NOT_LINKED)
                    .build();
        }

        otpService.generateOtp(normalizedPhone, AuthChannel.TELEGRAM);

        return AuthResult.builder()
                .status(AuthStatus.NEED_OTP)
                .channel(AuthChannel.TELEGRAM)
                .build();
    }

    public AuthResult verifyOtp(String phone, AuthChannel channel, String otp, String email) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        OtpValidationResult validation = otpService.validateOtp(normalizedPhone, channel, otp);

        if (!validation.isSuccess()) {
            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(validation.getReason())
                    .build();
        }

        AuthUserEntity userEntity = userService.findUserByPhone(normalizedPhone).orElse(null);

        if (userEntity == null) {
            if (channel == AuthChannel.EMAIL) {
                if (email == null || email.isBlank()) {
                    return AuthResult.builder()
                            .status(AuthStatus.FAILED)
                            .reason(AuthReason.EMAIL_REQUIRED)
                            .build();
                }

                email = email.trim().toLowerCase();
            }
            userEntity = userService.createUser(normalizedPhone, email);
        }

        String sessionId = sessionService.createSession(
                userEntity.getId(),
                userEntity.getPhone()
        );

        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .sessionId(sessionId)
                .userId(userEntity.getId())
                .build();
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

        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .sessionId(sessionId)
                .userId(userEntity.getId())
                .build();
    }

    public AuthResult changePassword(String phone, String oldPassword, String newPassword) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        boolean isChanged = userService.changeUserPassword(userEntity, oldPassword, newPassword);

        if (!isChanged) {
            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(AuthReason.INVALID_PASSWORD)
                    .build();
        }

        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .build();
    }

    public AuthResult verifyPassword(String phone, String password) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        boolean isValid = userService.verifyUserPassword(userEntity, password);

        if (!isValid) {
            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(AuthReason.INVALID_PASSWORD)
                    .build();
        }

        String sessionId = sessionService.createSession(userEntity.getId(), userEntity.getPhone());

        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .sessionId(sessionId)
                .userId(userEntity.getId())
                .build();
    }

    private AuthResult invalidPhone() {
        return AuthResult.builder()
                .status(AuthStatus.FAILED)
                .reason(AuthReason.NOT_NURTELECOM_CODE)
                .build();
    }
}