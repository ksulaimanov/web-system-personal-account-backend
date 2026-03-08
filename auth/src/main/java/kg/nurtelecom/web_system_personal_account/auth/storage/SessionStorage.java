package kg.nurtelecom.web_system_personal_account.auth.storage;

import kg.nurtelecom.web_system_personal_account.auth.redis.RedisService;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SessionStorage {
    private final RedisService redisService;

    @Value("${session.ttl}")
    private long sessionTtl;

    public SessionStorage(RedisService redisService) {
        this.redisService = redisService;
    }

    public void saveSession(String sessionId, SessionEntry session) {
        String key = buildKey(sessionId);
        redisService.set(key, session, sessionTtl);
    }

    public Optional<SessionEntry> getSession(String sessionId) {
        String key = buildKey(sessionId);
        return redisService.get(key)
                .map(v -> (SessionEntry) v);
    }

    public void deleteSession(String sessionId) {
        String key = buildKey(sessionId);
        redisService.delete(key);
    }

    public String buildKey(String sessionId) {
        return String.format("session:%s", sessionId);
    }
}
