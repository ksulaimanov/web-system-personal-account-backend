package kg.nurtelecom.web_system_personal_account.auth.service;

import java.util.Collections;
import java.util.Map;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthEventType;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthMethod;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthReason;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthStatus;
import kg.nurtelecom.web_system_personal_account.auth.payload.ClientInfo;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.telegram.TelegramLinkService;
import kg.nurtelecom.web_system_personal_account.auth.util.AuthUserDataNormalizer;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.EmailAlreadyUsedException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.EmailRequiredException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.InvalidOtpException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.InvalidPasswordException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.InvalidPhoneException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.OtpBlockedException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.OtpExpiredException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.PasswordAlreadySetException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.TelegramNotLinkedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class AuthFlowService {

    private final OtpService otpService;
    private final AuthUserService userService;
    private final TelegramLinkService telegramService;
    private final SessionService sessionService;
    private final AuthSecurityEventService eventService;

    public AuthResult initiateAuth(String phone) {
        String normalizedPhone = requireNormalizedPhone(phone);

        AuthUserEntity userEntity = userService.findUserByPhone(normalizedPhone).orElse(null);

        if (userEntity == null) {
            return needEmail();
        }

        if (hasTelegram(userEntity)) {
            otpService.issueOtp(normalizedPhone, normalizedPhone, AuthChannel.TELEGRAM);

            return otpSent(AuthChannel.TELEGRAM);
        }

        if (hasPassword(userEntity)) {
            return selectMethod();
        }

        return needEmail(AuthChannel.EMAIL);
    }

    public AuthResult requestEmailOtp(String phone, String email) {
        
        validateEmailRequired(email);

        String normalizedEmail = normalizeEmail(email);
        String normalizedPhone = requireNormalizedPhone(phone);
        
        ensureEmailNotTaken(normalizedPhone, normalizedEmail);

        otpService.issueOtp(normalizedPhone, normalizedEmail, AuthChannel.EMAIL);

        return otpSent(AuthChannel.EMAIL);
    }

    public AuthResult requestTelegramOtp(String phone) {
        String normalizedPhone = requireNormalizedPhone(phone);

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);
        telegramService.findActiveByUserId(userEntity.getId())
                .orElseThrow(TelegramNotLinkedException::new);

        otpService.issueOtp(normalizedPhone, normalizedPhone, AuthChannel.TELEGRAM);

        return otpSent(AuthChannel.TELEGRAM);
    }

    public AuthResult authenticateByOtp(
            String phone,
            AuthChannel channel,
            String otp,
            String email,
            ClientInfo clientInfo
    ) {
        String normalizedPhone = requireNormalizedPhone(phone);

        AuthMethod method = resolveMethod(channel);

        AuthUserEntity userEntity = userService
                .findUserByPhone(normalizedPhone)
                .orElse(null);

        try {
            otpService.validateOtp(normalizedPhone, channel, otp);
        } catch (RuntimeException ex) {

            logSecurityEvent(
                    userEntity,
                    AuthEventType.OTP_FAILED,
                    method,
                    false,
                    resolveReason(ex),
                    clientInfo,
                    Map.of("channel", channel.name())
            );

            throw ex;
        }

        userEntity = resolveOrCreateUser(userEntity, channel, normalizedPhone, email);

        String sessionId = sessionService.createSession(
                userEntity.getId(),
                userEntity.getPhone()
        );

        logSecurityEvent(
                userEntity,
                AuthEventType.LOGIN_SUCCESS,
                method,
                true,
                null,
                clientInfo,
                Map.of(
                        "session_id", sessionId,
                        "channel", channel.name()
                )
        );

        return buildSuccess(userEntity, sessionId);
    }

    public AuthResult initializePassword(String phone, String password) {
        String normalizedPhone = requireNormalizedPhone(phone);

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        if (userEntity.getPasswordHash() != null) {
            throw new PasswordAlreadySetException();
        }

        userService.setUserPassword(userEntity, password);

        return buildSuccessResult();
    }

    public AuthResult changePassword(String phone, String currentPassword, String newPassword, ClientInfo clientInfo) {
        String normalizedPhone = requireNormalizedPhone(phone);

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        boolean isChanged = userService.updateUserPassword(userEntity, currentPassword, newPassword);

        if (!isChanged) {
            logSecurityEvent(
                    userEntity,
                    AuthEventType.PASSWORD_INVALID,
                    AuthMethod.PASSWORD,
                    false,
                    AuthReason.INVALID_PASSWORD,
                    clientInfo,
                    null
            );

            throw new InvalidPasswordException();
        }

        logSecurityEvent(
                userEntity,
                AuthEventType.PASSWORD_CHANGED,
                AuthMethod.PASSWORD,
                true,
                null,
                clientInfo,
                null
        );

        return buildSuccessResult();
    }

    public AuthResult authenticateByPassword(String phone, String password, ClientInfo clientInfo) {
        String normalizedPhone = requireNormalizedPhone(phone);

        AuthUserEntity userEntity = userService.getUserByPhone(normalizedPhone);

        boolean isValid = userService.isUserPasswordValid(userEntity, password);

        if (!isValid) {
            logSecurityEvent(
                    userEntity,
                    AuthEventType.PASSWORD_INVALID,
                    AuthMethod.PASSWORD,
                    false,
                    AuthReason.INVALID_PASSWORD,
                    clientInfo,
                    null
            );

            throw new InvalidPasswordException();
        }

        String sessionId = sessionService.createSession(userEntity.getId(), userEntity.getPhone());

        logSecurityEvent(
                userEntity,
                AuthEventType.LOGIN_SUCCESS,
                AuthMethod.PASSWORD,
                true,
                null,
                clientInfo,
                Map.of("session_id", sessionId)
        );

        return buildSuccess(userEntity, sessionId);
    }

    private String requireNormalizedPhone(String phone) {
        String normalized = AuthUserDataNormalizer.normalize(phone);

        if (normalized == null) {
            throw new InvalidPhoneException();
        }

        return normalized;
    }

    private AuthMethod resolveMethod(AuthChannel channel) {
        return switch (channel) {
            case EMAIL -> AuthMethod.EMAIL_OTP;
            case TELEGRAM -> AuthMethod.TELEGRAM_OTP;
        };
    }

    private boolean hasTelegram(AuthUserEntity user) {
        return telegramService.findActiveByUserId(user.getId()).isPresent();
    }

    private boolean hasPassword(AuthUserEntity user) {
        return user.getPasswordHash() != null;
    }

    private void logSecurityEvent(
            AuthUserEntity user,
            AuthEventType eventType,
            AuthMethod method,
            boolean success,
            AuthReason reason,
            ClientInfo clientInfo,
            Map<String, Object> meta
    ) {
        try {
            eventService.logEvent(
                    user,
                    eventType,
                    method,
                    success,
                    reason != null ? reason.name() : null,
                    clientInfo,
                    meta == null ? Collections.emptyMap() : meta
            );
        } catch (Exception ex) {
            log.error(
                    "Audit logging failed: userId={}, eventType={}, method={}, success={}",
                    user != null ? user.getId() : null,
                    eventType, method, success, ex);
        }
    }

    private AuthUserEntity resolveOrCreateUser(
            AuthUserEntity user,
            AuthChannel channel,
            String phone,
            String email
    ) {
        if (user != null) {
            return user;
        }

        String normalizedEmail = email;

        if (channel == AuthChannel.EMAIL) {
            validateEmailRequired(email);
            normalizedEmail = normalizeEmail(email);
        }
        String ban = AuthUserDataNormalizer.normalizeBan(phone);

        return userService.createUser(phone, normalizedEmail, ban);
    }

    private AuthReason resolveReason(Exception ex) {
        if (ex instanceof OtpExpiredException) {
            return AuthReason.OTP_EXPIRED;
        }
        if (ex instanceof OtpBlockedException) {
            return AuthReason.TOO_MANY_ATTEMPTS;
        }
        if (ex instanceof InvalidOtpException) {
            return AuthReason.INVALID_OTP;
        }
        return null;
    }

    private void validateEmailRequired(String email) {
        if (email == null || email.isBlank()) {
            throw new EmailRequiredException();
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private void ensureEmailNotTaken(String phone, String email) {
        AuthUserEntity owner = userService.findUserByEmail(email).orElse(null);

        if (owner != null && !owner.getPhone().equals(phone)) {
            throw new EmailAlreadyUsedException();
        }
    }

    private AuthResult needEmail() {
        return AuthResult.builder()
                .status(AuthStatus.NEED_EMAIL)
                .build();
    }

    private AuthResult needEmail(AuthChannel channel) {
        return AuthResult.builder()
                .status(AuthStatus.NEED_EMAIL)
                .channel(channel)
                .build();
    }

    private AuthResult selectMethod() {
        return AuthResult.builder()
                .status(AuthStatus.SELECT_METHOD)
                .build();
    }

    private AuthResult otpSent(AuthChannel channel) {
        return AuthResult.builder()
                .status(AuthStatus.OTP_SENT)
                .channel(channel)
                .build();
    }

    private AuthResult buildSuccessResult() {
        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .build();
    }

    private AuthResult buildSuccess(AuthUserEntity user, String sessionId) {
        return AuthResult.builder()
                .status(AuthStatus.SUCCESS)
                .sessionId(sessionId)
                .userId(user.getId())
                .build();
    }
}