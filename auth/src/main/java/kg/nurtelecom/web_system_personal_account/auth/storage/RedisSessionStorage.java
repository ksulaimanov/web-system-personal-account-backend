package kg.nurtelecom.web_system_personal_account.auth.storage;

import kg.nurtelecom.web_system_personal_account.auth.redis.RedisService;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@AllArgsConstructor
public class RedisSessionStorage implements SessionStorage {

    private static final String KEY_PREFIX = "session:";
    private static final String USER_CURRENT_SESSION_PREFIX = "user:current_session:";

    private final RedisService redisService;

    @Override
    public void save(String sessionId, SessionEntry payload, long ttlSeconds) {
        String key = buildSessionKey(sessionId);
        redisService.set(key, payload, ttlSeconds);
    }

    @Override
    public Optional<SessionEntry> find(String sessionId) {
        String key = buildSessionKey(sessionId);
        return redisService.get(key)
                .map(value -> (SessionEntry) value);
    }

    @Override
    public void delete(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        String key = buildSessionKey(sessionId);
        redisService.delete(key);
    }

    @Override
    public Optional<String> getCurrentSessionIdForUser(UUID userId) {
        String key = buildUserCurrentSessionKey(userId);
        return redisService.get(key)
                .map(value -> (String) value);
    }

    @Override
    public void setCurrentSessionForUser(UUID userId, String sessionId, long ttlSeconds) {
        String key = buildUserCurrentSessionKey(userId);
        redisService.set(key, sessionId, ttlSeconds);
    }

    @Override
    public void clearCurrentSessionForUserIfMatch(UUID userId, String sessionId) {
        Optional<String> current = getCurrentSessionIdForUser(userId);
        if (current.isPresent() && sessionId.equals(current.get())) {
            redisService.delete(buildUserCurrentSessionKey(userId));
        }
    }

    private String buildSessionKey(String sessionId) {
        return KEY_PREFIX + sessionId;
    }

    private String buildUserCurrentSessionKey(UUID userId) {
        return USER_CURRENT_SESSION_PREFIX + userId;
    }
}