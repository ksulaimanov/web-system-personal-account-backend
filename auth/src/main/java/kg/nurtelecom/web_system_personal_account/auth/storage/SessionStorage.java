package kg.nurtelecom.web_system_personal_account.auth.storage;

import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;

import java.util.Optional;

public interface SessionStorage {

    void save(String sessionId, SessionEntry payload, long ttlSeconds);

    Optional<SessionEntry> find(String sessionId);

    void delete(String sessionId);
}
