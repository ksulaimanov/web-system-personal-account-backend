package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;
import kg.nurtelecom.web_system_personal_account.auth.storage.SessionStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {

    @Value("${session.ttl}")
    private long sessionTtlSeconds;

    private final SessionStorage storage;

    public String createSession(UUID userId, String phone) {
        terminatePreviousSessionForUser(userId);

        String sessionId = UUID.randomUUID().toString();
        SessionEntry entry = new SessionEntry(userId, phone, System.currentTimeMillis());
        storage.save(sessionId, entry, sessionTtlSeconds);
        storage.setCurrentSessionForUser(userId, sessionId, sessionTtlSeconds);
        return sessionId;
    }

    public Optional<SessionEntry> getSession(String sessionId) {
        return storage.find(sessionId);
    }

    public boolean validateSession(String sessionId) {
        return getSession(sessionId).isPresent();
    }

    public void invalidateSession(String sessionId) {
        storage.delete(sessionId);
    }

    public void logout(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        storage.find(sessionId).ifPresent(session -> {
            storage.delete(sessionId);
            storage.clearCurrentSessionForUserIfMatch(session.getUserId(), sessionId);
        });
    }

    private void terminatePreviousSessionForUser(UUID userId) {
        storage.getCurrentSessionIdForUser(userId).ifPresent(sessionId -> storage.delete(sessionId));
    }
}