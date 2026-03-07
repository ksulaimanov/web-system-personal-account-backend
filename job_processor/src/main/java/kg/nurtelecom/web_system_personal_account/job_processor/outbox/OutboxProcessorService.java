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
        List<OutboxEvent> toProcess = new ArrayList<>();

        for (OutboxEvent event : candidates) {
            int updated = repository.claim(event.getEventId(), lockedUntil);
            if (updated == 1) {
                toProcess.add(event);
            }
        }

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
        String batchSizeEnv = envProvider.getEnv("OUTBOX_BATCH_SIZE");
        int result = 20;
        if (batchSizeEnv != null && !batchSizeEnv.isBlank()) {
            try {
                result = Integer.parseInt(batchSizeEnv.trim());
            } catch (NumberFormatException numberFormatException) {
            }
        }
        return result;
    }

    private Duration getLockDuration() {
        String lockDurationEnv = envProvider.getEnv("OUTBOX_LOCK_DURATION");
        if (lockDurationEnv == null || lockDurationEnv.isBlank()) {
            return Duration.ofSeconds(60);
        }

        String raw = lockDurationEnv.trim();
        try {
            return Duration.ofSeconds(Long.parseLong(raw));
        } catch (NumberFormatException numberFormatException) {
            return Duration.ofSeconds(60);
        }
    }
}