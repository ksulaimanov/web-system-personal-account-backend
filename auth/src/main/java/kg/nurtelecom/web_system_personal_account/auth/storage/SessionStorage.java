package kg.nurtelecom.web_system_personal_account.auth.storage;

import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;

import java.util.Optional;
import java.util.UUID;

public interface SessionStorage {

    void save(String sessionId, SessionEntry payload, long ttlSeconds);

    Optional<SessionEntry> find(String sessionId);

    void delete(String sessionId);

    Optional<String> getCurrentSessionIdForUser(UUID userId);

    void setCurrentSessionForUser(UUID userId, String sessionId, long ttlSeconds);

    void clearCurrentSessionForUserIfMatch(UUID userId, String sessionId);
}