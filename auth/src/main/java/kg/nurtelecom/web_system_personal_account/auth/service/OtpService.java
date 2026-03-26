package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationDispatcher;
import kg.nurtelecom.web_system_personal_account.auth.storage.OtpStorage;
import kg.nurtelecom.web_system_personal_account.auth.storage.model.OtpEntry;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.InvalidOtpException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.OtpBlockedException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.OtpExpiredException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OtpService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final OtpStorage otpStorage;
    private final NotificationDispatcher notificationDispatcher;
    private final OtpBlockPolicy otpBlockPolicy;

    public void issueOtp(String key, String target, AuthChannel channel) {
        String code = buildOtp();

        OtpEntry otpEntry = new OtpEntry(
                code,
                0,
                System.currentTimeMillis(),
                null
        );

        otpStorage.saveOtp(key, channel, otpEntry);
        notificationDispatcher.sendOtp(target, channel, code);
    }

    public void validateOtp(String key, AuthChannel channel, String code) {
        OtpEntry entry = otpStorage.getOtp(key, channel)
                .orElseThrow(() -> new OtpExpiredException("OTP expired"));

        checkBlocked(entry);

        if (!entry.getCode().equals(code)) {
            handleInvalidCode(key, channel, entry);
            throw new InvalidOtpException();
        }

        otpStorage.deleteOtp(key, channel);
    }

    private void checkBlocked(OtpEntry entry) {
        if (entry.getBlockedUntil() != null &&
                entry.getBlockedUntil().isAfter(Instant.now())) {

            long retryAfter = Duration
                    .between(Instant.now(), entry.getBlockedUntil())
                    .getSeconds();

            throw new OtpBlockedException("OTP blocked! Retry after: " + retryAfter);
        }
    }

    private void handleInvalidCode(String key, AuthChannel channel, OtpEntry entry) {
        entry.setAttempts(entry.getAttempts() + 1);

        Duration blockDuration = otpBlockPolicy.resolveBlockDuration(entry.getAttempts());

        if (!blockDuration.isZero()) {
            entry.setBlockedUntil(Instant.now().plus(blockDuration));
        }

        otpStorage.saveOtp(key, channel, entry);

        if (!blockDuration.isZero()) {
            throw new OtpBlockedException("OTP blocked!");
        }
    }

    public String buildOtp() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }
}