package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import kg.nurtelecom.web_system_personal_account.common.scheduling.EnvProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.time.Duration;

@Service
public class OutboxProcessorService {

    private static final Logger log =  LoggerFactory.getLogger(OutboxProcessorService.class);

    private static final int MAX_LAST_ERROR_LENGTH = 500;

    private final OutboxEventRepository repository;
    private final EnvProvider envProvider;
    private final OutboxEventHandler eventHandler;

    public OutboxProcessorService(OutboxEventRepository repository, EnvProvider envProvider, OutboxEventHandler eventHandler) {
        this.repository = repository;
        this.envProvider = envProvider;
        this.eventHandler = eventHandler;
    }

    public void processBatch() {
        int batchSize = getBatchSize();
        List<OutboxEvent> candidates = repository.findEligible(batchSize);
        if (candidates.isEmpty()) {
            return;
        }

        Duration lockDuration = getLockDuration();
        OffsetDateTime lockedUntil = OffsetDateTime.now().plus(lockDuration);
        List<OutboxEvent> toProcess = claimEvents(candidates, lockedUntil);

        for (OutboxEvent event : toProcess) {
            try {
                eventHandler.handleOutboxEvent(event);
                repository.markSucceeded(event.getEventId());
            } catch (Exception exception) {
                log.warn("Outbox event handling failed, eventId={}, error={}", event.getEventId(), exception.getMessage());
                OffsetDateTime nextRetry = OffsetDateTime.now().plus(Duration.ofMinutes(3));
                repository.markRetryableError(event.getEventId(), nextRetry, exception.getMessage());
            }
        }
    }

    private int getBatchSize() {
        return envProvider.parseIntFromEnv("OUTBOX_BATCH_SIZE", 20);
    }

    private Duration getLockDuration() {
        long seconds = envProvider.parseLongFromEnv("OUTBOX_LOCK_DURATION", 60L);
        return Duration.ofSeconds(seconds);
    }

    private List<OutboxEvent> claimEvents(List<OutboxEvent> candidates, OffsetDateTime lockedUntil) {
        List<OutboxEvent> claimed = new ArrayList<>();
        for (OutboxEvent event : candidates) {
            int updated = repository.claim(event.getEventId(), lockedUntil);
            if (updated == 1) {
                claimed.add(event);
            }
        }
        return claimed;
    }

    private static String shortenMessage(Exception exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = exception.getClass().getSimpleName();
        }
        if (message.length() > MAX_LAST_ERROR_LENGTH) {
            return message.substring(0, MAX_LAST_ERROR_LENGTH);
        }
        return message;
    }
}