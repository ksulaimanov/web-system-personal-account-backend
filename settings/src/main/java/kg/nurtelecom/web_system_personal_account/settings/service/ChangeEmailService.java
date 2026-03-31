package kg.nurtelecom.web_system_personal_account.settings.service;

import jakarta.transaction.Transactional;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationDispatcher;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.auth.service.OtpBlockPolicy;
import kg.nurtelecom.web_system_personal_account.auth.service.OtpService;
import kg.nurtelecom.web_system_personal_account.auth.service.PasswordService;
import kg.nurtelecom.web_system_personal_account.auth.util.AuthUserDataNormalizer;
import kg.nurtelecom.web_system_personal_account.settings.payload.request.ConfirmEmailChangeRequest;
import kg.nurtelecom.web_system_personal_account.settings.payload.request.InitEmailChangeRequest;
import kg.nurtelecom.web_system_personal_account.settings.enums.ChangeEmailErrorCode;
import kg.nurtelecom.web_system_personal_account.settings.exception.ChangeEmailException;
import kg.nurtelecom.web_system_personal_account.settings.storage.EmailChangeOtpStorage;
import kg.nurtelecom.web_system_personal_account.settings.storage.model.EmailChangeOtpEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChangeEmailService {

    private final AuthUserRepository userRepository;
    private final PasswordService passwordService;
    private final OtpService otpService;
    private final OtpBlockPolicy otpBlockPolicy;
    private final NotificationDispatcher notificationDispatcher;
    private final EmailChangeOtpStorage otpStorage;


    public void initEmailChange(InitEmailChangeRequest command) {
        AuthUserEntity user = requireUserById(command.userId());

        verifyCurrentPassword(user, command.currentPassword());

        String normalizedEmail = AuthUserDataNormalizer.normalizeEmail(command.newEmail());
        verifyEmailUniqueness(normalizedEmail);

        String code = otpService.buildOtp();

        EmailChangeOtpEntry entry = new EmailChangeOtpEntry(
                command.userId(),
                normalizedEmail,
                code,
                0,
                System.currentTimeMillis(),
                null
        );

        otpStorage.save(command.userId(), entry);
        notificationDispatcher.sendOtp(normalizedEmail, AuthChannel.EMAIL, code);
    }

    @Transactional
    public void confirmEmailChange(ConfirmEmailChangeRequest command) {
        String normalizedEmail = AuthUserDataNormalizer.normalizeEmail(command.newEmail());

        EmailChangeOtpEntry entry = otpStorage.find(command.userId())
                .orElseThrow(() -> new ChangeEmailException(ChangeEmailErrorCode.OTP_EXPIRED));

        checkNotBlocked(entry);
        verifyOtpCode(command.userId(), entry, normalizedEmail, command.otp());

        verifyEmailUniqueness(normalizedEmail);

        AuthUserEntity user = requireUserById(command.userId());
        user.setEmail(normalizedEmail);
        userRepository.save(user);

        otpStorage.delete(command.userId());
    }


    private AuthUserEntity requireUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ChangeEmailException(ChangeEmailErrorCode.UNAUTHORIZED));
    }

    private void verifyCurrentPassword(AuthUserEntity user, String currentPassword) {
        if (!passwordService.verifyPasswordHash(currentPassword, user.getPasswordHash())) {
            throw new ChangeEmailException(ChangeEmailErrorCode.UNAUTHORIZED);
        }
    }

    private void verifyEmailUniqueness(String normalizedEmail) {
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ChangeEmailException(ChangeEmailErrorCode.EMAIL_ALREADY_USED);
        }
    }

    private void checkNotBlocked(EmailChangeOtpEntry entry) {
        if (entry.getBlockedUntil() != null &&
                entry.getBlockedUntil().isAfter(Instant.now())) {
            throw new ChangeEmailException(ChangeEmailErrorCode.TOO_MANY_ATTEMPTS);
        }
    }

    private void verifyOtpCode(
            UUID userId,
            EmailChangeOtpEntry entry,
            String normalizedEmail,
            String otp
    ) {
        if (!entry.getNewEmail().equals(normalizedEmail)) {
            throw new ChangeEmailException(ChangeEmailErrorCode.OTP_EXPIRED);
        }

        if (!entry.getCode().equals(otp)) {
            handleInvalidOtp(userId, entry);
            throw new ChangeEmailException(ChangeEmailErrorCode.INVALID_OTP);
        }
    }

    private void handleInvalidOtp(UUID userId, EmailChangeOtpEntry entry) {
        entry.setAttempts(entry.getAttempts() + 1);

        Duration blockDuration = otpBlockPolicy.resolveBlockDuration(entry.getAttempts());

        if (!blockDuration.isZero()) {
            entry.setBlockedUntil(Instant.now().plus(blockDuration));
            otpStorage.save(userId, entry);
            throw new ChangeEmailException(ChangeEmailErrorCode.TOO_MANY_ATTEMPTS);
        }

        otpStorage.save(userId, entry);
    }
}