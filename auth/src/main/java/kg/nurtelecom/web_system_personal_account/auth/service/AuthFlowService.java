package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.*;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.OtpValidationResult;
import kg.nurtelecom.web_system_personal_account.auth.telegram.TelegramLinkService;
import kg.nurtelecom.web_system_personal_account.common.exception.InvalidPhoneException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

@Slf4j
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
        String normalizedPhone = requireNormalizedPhone(phone);

        AuthUserEntity userEntity = userService.findUserByPhone(normalizedPhone).orElse(null);

        if (userEntity == null) {
            return AuthResult.builder()
                    .status(AuthStatus.NEED_EMAIL)
                    .build();
        }

        AuthUserTelegramEntity telegramEntity = telegramService.getActiveByUserId(userEntity.getId());

        if (telegramEntity != null) {
            return AuthResult.builder()
                    .status(AuthStatus.OTP_SENT)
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
        String normalizedPhone = requireNormalizedPhone(phone);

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

        otpService.generateOtp(normalizedPhone, email, AuthChannel.EMAIL);

        return AuthResult.builder()
                .status(AuthStatus.OTP_SENT)
                .channel(AuthChannel.EMAIL)
                .build();
    }

    public AuthResult sendOtpToTelegram(String phone) {
        String normalizedPhone = requireNormalizedPhone(phone);

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);
        AuthUserTelegramEntity telegramEntity = telegramService.getActiveByUserId(userEntity.getId());

        if (telegramEntity == null) {
            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(AuthReason.TELEGRAM_IS_NOT_LINKED)
                    .build();
        }

        otpService.generateOtp(normalizedPhone, normalizedPhone, AuthChannel.TELEGRAM);

        return AuthResult.builder()
                .status(AuthStatus.OTP_SENT)
                .channel(AuthChannel.TELEGRAM)
                .build();
    }

    public AuthResult verifyOtp(String phone, AuthChannel channel, String otp, String email, String ip, String userAgent) {
        AuthMethod method =
                channel == AuthChannel.EMAIL
                        ? AuthMethod.EMAIL_OTP
                        : AuthMethod.TELEGRAM_OTP;

        String normalizedPhone = requireNormalizedPhone(phone);

        OtpValidationResult validation = otpService.validateOtp(normalizedPhone, channel, otp);
        AuthUserEntity userEntity = userService
                .findUserByPhone(normalizedPhone)
                .orElse(null);

        if (!validation.isSuccess()) {


            audit(
                    userEntity,
                    AuthEventType.OTP_FAILED,
                    method,
                    false,
                    validation.getReason(),
                    ip,
                    userAgent,
                    Map.of("channel", channel.name())
            );

            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(validation.getReason())
                    .build();
        }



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

        audit(
                userEntity,
                AuthEventType.LOGIN_SUCCESS,
                method,
                true,
                null,
                ip,
                userAgent,
                Map.of(
                        "session_id", sessionId,
                        "channel", channel.name()
                )
        );

        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .sessionId(sessionId)
                .userId(userEntity.getId())
                .build();
    }

    public AuthResult setPassword(String phone, String password) {
        String normalizedPhone = requireNormalizedPhone(phone);

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        if (userEntity.getPasswordHash() != null) {
            return AuthResult.builder()
                    .status(AuthStatus.FAILED)
                    .reason(AuthReason.PASSWORD_ALREADY_SETTED)
                    .build();
        }

        userService.setUserPassword(userEntity, password);

        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .build();
    }

    public AuthResult changePassword(String phone, String currentPassword, String newPassword, String ip, String userAgent) {
        String normalizedPhone = requireNormalizedPhone(phone);

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        boolean isChanged = userService.changeUserPassword(userEntity, currentPassword, newPassword);

        if (!isChanged) {

            audit(
                    userEntity,
                    AuthEventType.PASSWORD_INVALID,
                    AuthMethod.PASSWORD,
                    false,
                    AuthReason.INVALID_PASSWORD,
                    ip,
                    userAgent,
                    null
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
                userAgent,
                null
        );

        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .build();
    }

    public AuthResult verifyPassword(String phone, String password, String ip, String userAgent) {
        String normalizedPhone = requireNormalizedPhone(phone);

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
                    userAgent,
                    null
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
                userAgent,
                Map.of("session_id", sessionId)
        );

        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .sessionId(sessionId)
                .userId(userEntity.getId())
                .build();
    }

    private String requireNormalizedPhone(String phone) {
        String normalized = normalizePhoneService.normalizePhone(phone);

        if (normalized == null) {
            throw new InvalidPhoneException();
        }

        return normalized;
    }

    private void audit(
            AuthUserEntity user,
            AuthEventType eventType,
            AuthMethod method,
            boolean success,
            AuthReason reason,
            String ip,
            String userAgent,
            Map<String, Object> meta
    ) {
        try {
            eventService.logEvent(
                    user,
                    eventType,
                    method,
                    success,
                    reason != null ? reason.name() : null,
                    ip,
                    userAgent,
                    meta == null ? Collections.emptyMap() : meta            );
        } catch (Exception e) {
            log.error("Audit failed", e);
        }
    }
}