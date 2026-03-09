package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.storage.OtpStorage;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class OtpService {
    private final OtpStorage otpStorage;

    public OtpService(OtpStorage otpStorage) {
        this.otpStorage = otpStorage;
    }

    public String buildOtp() {
        return String.format("%06d", new Random().nextInt(999999));
    }
}
