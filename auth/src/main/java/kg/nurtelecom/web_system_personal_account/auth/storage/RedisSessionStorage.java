package kg.nurtelecom.web_system_personal_account.auth.storage;

import kg.nurtelecom.web_system_personal_account.auth.redis.RedisService;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@AllArgsConstructor
public class RedisSessionStorage implements SessionStorage {

    private static final String KEY_PREFIX = "session:";

    private final RedisService redisService;

    @Override
    public void save(String sessionId, SessionEntry payload, long ttlSeconds) {
        String key = buildKey(sessionId);
        redisService.set(key, payload, ttlSeconds);
    }

    @Override
    public Optional<SessionEntry> find(String sessionId) {
        String key = buildKey(sessionId);
        return redisService.get(key)
                .map(value -> (SessionEntry) value);
    }

    @Override
    public void delete(String sessionId) {
        String key = buildKey(sessionId);
        redisService.delete(key);
    }

    private String buildKey(String sessionId) {
        return KEY_PREFIX + sessionId;
    }
}