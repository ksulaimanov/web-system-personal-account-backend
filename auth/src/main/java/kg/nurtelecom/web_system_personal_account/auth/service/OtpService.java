package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationChannel;
import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationRouter;
import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationService;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.OtpValidationResult;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.OtpEntry;
import kg.nurtelecom.web_system_personal_account.auth.storage.OtpStorage;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.Random;

@Service
public class OtpService {

    private final OtpStorage otpStorage;
    private final NotificationService notificationService;
    private final NotificationRouter notificationRouter;
    private final Random random;

    public OtpService(
            OtpStorage otpStorage,
            NotificationService notificationService,
            NotificationRouter notificationRouter
    ) {
        this.otpStorage = otpStorage;
        this.notificationService = notificationService;
        this.notificationRouter = notificationRouter;
        this.random = new Random();
    }

    public void generateOtp(String phone, AuthChannel channel) {
        String code = this.buildOtp();

        OtpEntry otpEntry = new OtpEntry(
                code,
                0,
                System.currentTimeMillis(),
                0
        );

        this.otpStorage.saveOtp(phone, channel, otpEntry);
        this.notificationService.sendOtp(phone, channel, code);
    }

    public void generateEmailOtp(String phone, String email) {
        String code = this.buildOtp();

        OtpEntry otpEntry = new OtpEntry(
                code,
                0,
                System.currentTimeMillis(),
                0
        );

        this.otpStorage.saveOtp(phone, AuthChannel.EMAIL, otpEntry);

        this.notificationRouter.sendOtp(
                NotificationChannel.EMAIL,
                email,
                code,
                Map.of()
        );
    }

    public OtpValidationResult validateOtp(String phone, AuthChannel channel, String code) {
        Optional<OtpEntry> savedOtp = this.otpStorage.getOtp(phone, channel);

        if (savedOtp.isEmpty()) {
            return OtpValidationResult.expired();
        }

        OtpEntry entry = savedOtp.get();

        OtpValidationResult blockedResult = this.checkBlocked(entry);
        if (blockedResult != null) {
            return blockedResult;
        }

        if (!this.isCodeValid(entry, code)) {
            return this.handleInvalidCode(phone, channel, entry);
        }

        return this.handleSuccess(phone, channel);
    }

    public void deleteOtp(String phone, AuthChannel channel) {
        this.otpStorage.deleteOtp(phone, channel);
    }

    public String buildOtp() {
        return String.format("%06d", this.random.nextInt(1_000_000));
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

        long blockSeconds = this.calculateBlockTime(entry.getAttempts());

        if (blockSeconds > 0) {
            entry.setBlockedUntil(System.currentTimeMillis() + blockSeconds * 1000);
        }

        this.otpStorage.saveOtp(phone, channel, entry);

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
        this.deleteOtp(phone, channel);
        return OtpValidationResult.success();
    }
}