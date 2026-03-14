package kg.nurtelecom.web_system_personal_account.auth.storage;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.OtpEntry;
import kg.nurtelecom.web_system_personal_account.auth.redis.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor()
public class OtpStorage {

    private final RedisService redisService;

    @Value("${otp.ttl}")
    private long otpTtl;

    public void saveOtp(String phone, AuthChannel channel, OtpEntry value) {
        String key = buildKey(phone, channel);
        redisService.set(key, value, otpTtl);
    }

    public Optional<OtpEntry> getOtp(String phone, AuthChannel channel) {
        String key = buildKey(phone, channel);
        return redisService.get(key)
                .map(value -> (OtpEntry) value);
    }

    public void deleteOtp(String phone, AuthChannel channel) {
        String key = buildKey(phone, channel);
        redisService.delete(key);
    }

    public String buildKey(String phone, AuthChannel channel) {
        return String.format("otp:%s:%s", phone, channel);
    }
}
