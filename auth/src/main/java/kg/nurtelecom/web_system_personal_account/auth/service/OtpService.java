package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationDispatcher;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.OtpValidationResult;
import kg.nurtelecom.web_system_personal_account.auth.storage.model.OtpEntry;
import kg.nurtelecom.web_system_personal_account.auth.storage.OtpStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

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

    public OtpValidationResult validateOtp(String phone, AuthChannel channel, String code) {
        Optional<OtpEntry> savedOtp = otpStorage.getOtp(phone, channel);

        if (savedOtp.isEmpty()) {
            return OtpValidationResult.expired();
        }

        OtpEntry entry = savedOtp.get();

        OtpValidationResult blockedResult = checkBlocked(entry);
        if (blockedResult != null) {
            return blockedResult;
        }

        if (!isCodeValid(entry, code)) {
            return handleInvalidCode(phone, channel, entry);
        }

        return handleSuccess(phone, channel);
    }

    public void deleteOtp(String phone, AuthChannel channel) {
        otpStorage.deleteOtp(phone, channel);
    }

    public String buildOtp() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    private OtpValidationResult checkBlocked(OtpEntry entry) {
        Instant now = Instant.now();

        if (entry.getBlockedUntil() != null && entry.getBlockedUntil().isAfter(now)) {
            long retryAfter = Duration.between(now, entry.getBlockedUntil()).getSeconds();

            return OtpValidationResult.blocked(retryAfter);
        }

        return null;
    }

    private boolean isCodeValid(OtpEntry entry, String code) {
        return entry.getCode().equals(code);
    }

    private OtpValidationResult handleInvalidCode(
            String phone,
            AuthChannel channel,
            OtpEntry entry
    ) {
        entry.setAttempts(entry.getAttempts() + 1);

        Duration blockDuration = otpBlockPolicy.resolveBlockDuration(entry.getAttempts());

        if (!blockDuration.isZero()) {
            entry.setBlockedUntil(Instant.now().plus(blockDuration));
        }

        otpStorage.saveOtp(phone, channel, entry);

        if (!blockDuration.isZero()) {
            return OtpValidationResult.blocked(blockDuration.getSeconds());
        }

        return OtpValidationResult.invalid();
    }

    private OtpValidationResult handleSuccess(String phone, AuthChannel channel) {
        deleteOtp(phone, channel);
        return OtpValidationResult.success();
    }
}