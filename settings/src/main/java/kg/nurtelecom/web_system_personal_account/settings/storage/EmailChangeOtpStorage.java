package kg.nurtelecom.web_system_personal_account.settings.storage;

import kg.nurtelecom.web_system_personal_account.auth.redis.RedisService;
import kg.nurtelecom.web_system_personal_account.settings.storage.model.EmailChangeOtpEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EmailChangeOtpStorage {

    private final RedisService redisService;

    @Value("${otp.ttl}")
    private long otpTtl;


    public void save(UUID userId, EmailChangeOtpEntry entry) {
        redisService.set(buildKey(userId), entry, otpTtl);
    }

    public Optional<EmailChangeOtpEntry> find(UUID userId) {
        return redisService.get(buildKey(userId))
                .map(value -> (EmailChangeOtpEntry) value);
    }

    public void delete(UUID userId) {
        redisService.delete(buildKey(userId));
    }


    private String buildKey(UUID userId) {
        return "email_change_otp:" + userId;
    }
}