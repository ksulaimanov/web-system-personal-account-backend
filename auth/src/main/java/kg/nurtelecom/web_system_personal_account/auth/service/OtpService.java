package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationDispatcher;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.OtpValidationResult;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.OtpEntry;
import kg.nurtelecom.web_system_personal_account.auth.storage.OtpStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final OtpStorage otpStorage;
    private final NotificationDispatcher notificationDispatcher;

    public void issueOtp(String key, String target, AuthChannel channel) {
        String code = buildOtp();
        OtpEntry otpEntry = new OtpEntry(
                code,
                0,
                System.currentTimeMillis(),
                0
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
        long now = System.currentTimeMillis();

        if (entry.getBlockedUntil() > now) {
            long retryAfter = (entry.getBlockedUntil() - now) / 1000;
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

        long blockSeconds = calculateBlockTime(entry.getAttempts());

        if (blockSeconds > 0) {
            entry.setBlockedUntil(System.currentTimeMillis() + blockSeconds * 1000);
        }

        otpStorage.saveOtp(phone, channel, entry);

        if (blockSeconds > 0) {
            return OtpValidationResult.blocked(blockSeconds);
        }

        return OtpValidationResult.invalid();
    }

    private long calculateBlockTime(int attempts) {
        if (attempts >= 15) {
            return 86400;
        }
        if (attempts == 10) {
            return 600;
        }
        if (attempts == 8) {
            return 180;
        }
        if (attempts == 5) {
            return 60;
        }
        return 0;
    }

    private OtpValidationResult handleSuccess(String phone, AuthChannel channel) {
        deleteOtp(phone, channel);
        return OtpValidationResult.success();
    }
}