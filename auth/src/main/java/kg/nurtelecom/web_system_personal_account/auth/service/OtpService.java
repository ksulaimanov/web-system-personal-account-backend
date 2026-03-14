package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.notification.NotificationService;
import kg.nurtelecom.web_system_personal_account.auth.notification.SendResult;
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
    private final Random random;

    public OtpService(
            OtpStorage otpStorage,
            NotificationService notificationService
    ) {
        this.otpStorage = otpStorage;
        this.notificationService = notificationService;
        this.random = new Random();
    }

    public void generateOtp(String phone, String channel) {
        String code = this.buildOtp();
        OtpEntry otpEntry = new OtpEntry(code, 0, System.currentTimeMillis());
        this.otpStorage.saveOtp(phone, channel, otpEntry);
        this.notificationService.sendOtp(phone, channel, code);
    }

    public SendResult generateOtp(
            String phone,
            String channel,
            String destination,
            Map<String, Object> meta
    ) {
        String code = this.buildOtp();
        OtpEntry otpEntry = new OtpEntry(code, 0, System.currentTimeMillis());
        this.otpStorage.saveOtp(phone, channel, otpEntry);

        SendResult sendResult = this.notificationService.sendOtp(
                channel,
                destination,
                code,
                meta
        );

        if (sendResult != SendResult.SENT) {
            this.otpStorage.deleteOtp(phone, channel);
        }

        return sendResult;
    }

    public boolean validateOtp(String phone, String channel, String code) {
        Optional<OtpEntry> savedOtp = this.otpStorage.getOtp(phone, channel);

        if (savedOtp.isEmpty()) {
            return false;
        }

        if (!savedOtp.get().getCode().equals(code)) {
            savedOtp.get().setAttempts(savedOtp.get().getAttempts() + 1);
            this.otpStorage.saveOtp(phone, channel, savedOtp.get());

            if (savedOtp.get().getAttempts() >= 5) {
                this.deleteOtp(phone, channel);
            }

            return false;
        }

        this.deleteOtp(phone, channel);
        return true;
    }

    public void deleteOtp(String phone, String channel) {
        this.otpStorage.deleteOtp(phone, channel);
    }

    public String buildOtp() {
        return String.format("%06d", this.random.nextInt(1_000_000));
    }
}