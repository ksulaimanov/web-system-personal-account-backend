package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.redis.model.OtpEntry;
import kg.nurtelecom.web_system_personal_account.auth.storage.OtpStorage;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Random;

@Service
public class OtpService {

    private final OtpStorage otpStorage;

    public OtpService(OtpStorage otpStorage) {
        this.otpStorage = otpStorage;
    }

    public String generateOtp(String phone, String channel) {
        String code = buildOtp();
        OtpEntry otpEntry = new OtpEntry(code, 0, System.currentTimeMillis());
        otpStorage.saveOtp(phone, channel, otpEntry);
        return code;
    }

    public boolean validateOtp(String phone, String channel, String code) {
        Optional<OtpEntry> savedOtp = otpStorage.getOtp(phone, channel);

        if (savedOtp.isEmpty()) {
            return false;
        }

        if (!savedOtp.get().getCode().equals(code)) {
            savedOtp.get().setAttempts(savedOtp.get().getAttempts() + 1);
            otpStorage.saveOtp(phone, channel, savedOtp.get());
        }

        if (savedOtp.get().getAttempts() >= 5) {
            deleteOtp(phone, channel);
            return false;
        }

        return true;
    }

    public Optional<OtpEntry> getOtp(String phone, String channel) {
        return otpStorage.getOtp(phone, channel);
    }

    public void deleteOtp(String phone, String channel) {
        otpStorage.deleteOtp(phone, channel);
    }

    public String buildOtp() {
        return String.format("%06d", new Random().nextInt(999999));
    }
}
