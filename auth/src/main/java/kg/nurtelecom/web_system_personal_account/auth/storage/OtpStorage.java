package kg.nurtelecom.web_system_personal_account.auth.storage;

import kg.nurtelecom.web_system_personal_account.auth.redis.model.OtpEntry;
import kg.nurtelecom.web_system_personal_account.auth.redis.RedisService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class OtpStorage {

    private final RedisService redisService;

    @Value("${otp.ttl}")
    private long otpTtl;

    public OtpStorage(RedisService redisService) {
        this.redisService = redisService;
    }

    public void saveOtp(String phone, String channel, OtpEntry value) {
        String key = buildKey(phone, channel);
        redisService.set(key, value, otpTtl);
    }

    public Optional<OtpEntry> getOtp(String phone, String channel) {
        String key = buildKey(phone, channel);
        return redisService.get(key)
                .map(value -> (OtpEntry) value);
    }

    public void deleteOtp(String phone, String channel) {
        String key = buildKey(phone, channel);
        redisService.delete(key);
    }

    public String buildKey(String phone, String channel) {
        return String.format("otp:%s:%s", phone, channel);
    }
}
