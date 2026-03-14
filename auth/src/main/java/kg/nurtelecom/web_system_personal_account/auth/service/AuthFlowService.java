package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.*;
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
    private final AuthSecurityEventService eventService;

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

        otpService.generateOtp(normalizedPhone, AuthChannel.EMAIL);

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

    public AuthResult verifyOtp(String phone, AuthChannel channel, String otp, String email, String ip, String userAgent) {

        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        OtpValidationResult validation = otpService.validateOtp(normalizedPhone, channel, otp);


        AuthMethod method = channel == AuthChannel.EMAIL ? AuthMethod.EMAIL_OTP : AuthMethod.TELEGRAM_OTP;

        if (!validation.isSuccess()) {

            audit(
                    null,
                    AuthEventType.OTP_FAILED,
                    method,
                    false,
                    validation.getReason(),
                    ip,
                    userAgent
            );

            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(validation.getReason())
                    .build();
        }

        AuthUserEntity userEntity = userService.findUserByPhone(normalizedPhone).orElse(null);

        if (userEntity == null) {
            if (channel == AuthChannel.EMAIL && (email == null || email.isBlank())) {
                return AuthResult.builder()
                        .status(AuthStatus.FAILED)
                        .reason(AuthReason.EMAIL_REQUIRED)
                        .build();
            }

            userEntity = userService.createUser(normalizedPhone, email);
        }

        String sessionId = sessionService.createSession(
                userEntity.getId(),
                userEntity.getPhone()
        );

        audit(
                userEntity,
                AuthEventType.LOGIN_SUCCESS,
                method,
                true,
                null,
                ip,
                userAgent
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

    public AuthResult changePassword(String phone, String oldPassword, String newPassword, String ip, String userAgent) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        boolean isChanged = userService.changeUserPassword(userEntity, oldPassword, newPassword);

        if (!isChanged) {

            audit(
                    userEntity,
                    AuthEventType.PASSWORD_INVALID,
                    AuthMethod.PASSWORD,
                    false,
                    AuthReason.INVALID_PASSWORD,
                    ip,
                    userAgent
            );

            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(AuthReason.INVALID_PASSWORD)
                    .build();
        }

        audit(
                userEntity,
                AuthEventType.PASSWORD_CHANGED,
                AuthMethod.PASSWORD,
                true,
                null,
                ip,
                userAgent
        );

        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .build();
    }

    public AuthResult verifyPassword(String phone, String password, String ip, String userAgent) {

        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        if (normalizedPhone == null) {
            return invalidPhone();
        }

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        boolean isValid = userService.verifyUserPassword(userEntity, password);

        if (!isValid) {

            audit(
                    userEntity,
                    AuthEventType.PASSWORD_INVALID,
                    AuthMethod.PASSWORD,
                    false,
                    AuthReason.INVALID_PASSWORD,
                    ip,
                    userAgent
            );

            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(AuthReason.INVALID_PASSWORD)
                    .build();
        }

        String sessionId = sessionService.createSession(userEntity.getId(), userEntity.getPhone());

        audit(
                userEntity,
                AuthEventType.LOGIN_SUCCESS,
                AuthMethod.PASSWORD,
                true,
                null,
                ip,
                userAgent
        );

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

    private void audit(
            AuthUserEntity user,
            AuthEventType eventType,
            AuthMethod method,
            boolean success,
            AuthReason reason,
            String ip,
            String userAgent
    ) {
        eventService.logEvent(
                user,
                eventType,
                method,
                success,
                reason != null ? reason.name() : null,
                ip,
                userAgent
        );
    }
}