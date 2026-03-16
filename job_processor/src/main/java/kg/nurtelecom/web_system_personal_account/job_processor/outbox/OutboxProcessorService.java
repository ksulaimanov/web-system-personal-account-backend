package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import kg.nurtelecom.web_system_personal_account.job_processor.outbox.backoff.OutboxBackoffCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.time.Duration;
import java.util.UUID;

@Service
public class OutboxProcessorService {

    private static final Logger log = LoggerFactory.getLogger(OutboxProcessorService.class);
    private static final int MAX_LAST_ERROR_LENGTH = 500;

    private static final int DEFAULT_BATCH_SIZE = 20;
    private static final long DEFAULT_LOCK_DURATION_SECONDS = 60L;

    private final OutboxEventRepository repository;
    private final Environment springEnvironment;
    private final OutboxBackoffCalculator backoffCalculator;
    private final OutboxHandlerRegistry handlerRegistry;
    private final String instanceId;

    public OutboxProcessorService(OutboxEventRepository repository,
                                  Environment springEnvironment,
                                  OutboxBackoffCalculator backoffCalculator,
                                  OutboxHandlerRegistry handlerRegistry) {
        this.repository = repository;
        this.springEnvironment = springEnvironment;
        this.backoffCalculator = backoffCalculator;
        this.handlerRegistry = handlerRegistry;
        this.instanceId = UUID.randomUUID().toString();
    }

    @Transactional
    public void processBatch() {
        MDC.put("instance_id", instanceId);
        try {
            long startTime = System.currentTimeMillis();
            log.info("Outbox job started");

            int batchSize = getBatchSize();
            List<OutboxEvent> candidates = repository.findEligible(batchSize);
            int selectedCount = candidates.size();

            if (selectedCount == 0) {
                logBatchFinished(startTime, 0, 0, 0, 0, 0);
                return;
            }

            Duration lockDuration = getLockDuration();
            OffsetDateTime lockedUntil = OffsetDateTime.now().plus(lockDuration);
            List<OutboxEvent> toProcess = claimEvents(candidates, lockedUntil);
            int processedCount = toProcess.size();

            int succeededCount = 0;
            int retryCount = 0;
            int failedCount = 0;

            for (OutboxEvent event : toProcess) {
                try {
                    processEvent(event);
                    succeededCount++;
                } catch (Exception processingError) {
                    log.warn("Outbox event handling failed, eventId={}, eventType={}, error={}",
                            event.getEventId(), event.getEventType(), processingError.getMessage());

                    handleProcessingFailure(event, processingError);

                    if (OutboxErrorClassifier.isPermanent(processingError)) {
                        failedCount++;
                    } else {
                        retryCount++;
                    }
                }
            }

            logBatchFinished(startTime, selectedCount, processedCount, succeededCount, retryCount, failedCount);

        } finally {
            MDC.remove("instance_id");
        }
    }

    private void processEvent(OutboxEvent event) throws Exception {
        OutboxEventHandler handler = handlerRegistry.getHandler(event.getEventType());

        if (handler == null) {
            throw new PermanentOutboxException(
                    "No handler for event type " + event.getEventType()
            );
        }

        handler.handleOutboxEvent(event);

        recordSuccess(event);
    }

    private void recordSuccess(OutboxEvent event) {
        repository.markSucceeded(event.getEventId());

        log.info(
                "Outbox transition PENDING->SUCCEEDED eventId={}, eventType={}, aggregateType={}, attempt_count={}",
                event.getEventId(),
                event.getEventType(),
                event.getAggregateType(),
                event.getAttemptCount()
        );
    }

    private void logBatchFinished(long startTime,
                                  int selectedCount,
                                  int processedCount,
                                  int succeededCount,
                                  int retryCount,
                                  int failedCount) {
        long durationMs = System.currentTimeMillis() - startTime;
        log.info("Outbox job finished, duration_ms={}, selected_count={}, processed_count={}, succeeded_count={}, retry_count={}, failed_count={}",
                durationMs, selectedCount, processedCount, succeededCount, retryCount, failedCount);
    }

    private int getBatchSize() {
        String value = springEnvironment.getProperty("OUTBOX_BATCH_SIZE", String.valueOf(DEFAULT_BATCH_SIZE));
        if (value == null || value.isBlank()) {
            return DEFAULT_BATCH_SIZE;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed > 0 ? parsed : DEFAULT_BATCH_SIZE;
        } catch (NumberFormatException e) {
            return DEFAULT_BATCH_SIZE;
        }
    }

    private Duration getLockDuration() {
        String value = springEnvironment.getProperty("OUTBOX_LOCK_DURATION", String.valueOf(DEFAULT_LOCK_DURATION_SECONDS));
        if (value == null || value.isBlank()) {
            return Duration.ofSeconds(DEFAULT_LOCK_DURATION_SECONDS);
        }
        try {
            long seconds = Long.parseLong(value.trim());
            return Duration.ofSeconds(seconds > 0 ? seconds : DEFAULT_LOCK_DURATION_SECONDS);
        } catch (NumberFormatException e) {
            return Duration.ofSeconds(DEFAULT_LOCK_DURATION_SECONDS);
        }
    }

    private List<OutboxEvent> claimEvents(List<OutboxEvent> candidates, OffsetDateTime lockedUntil) {
        List<OutboxEvent> claimed = new ArrayList<>();
        for (OutboxEvent event : candidates) {
            int updated = repository.claim(event.getEventId(), lockedUntil);
            if (updated == 1) {
                log.info("Outbox event claimed, eventId={}, eventType={}, aggregateType={}, attempt_count={}",
                        event.getEventId(), event.getEventType(), event.getAggregateType(), event.getAttemptCount());
                claimed.add(event);
            } else {
                log.info("Outbox event skipped (already locked), eventId={}, eventType={}, aggregateType={}, attempt_count={}",
                        event.getEventId(), event.getEventType(), event.getAggregateType(), event.getAttemptCount());
            }
        }
        return claimed;
    }

    private static String shortenMessage(Exception processingError) {
        String message = processingError.getMessage();
        if (message == null) {
            message = processingError.getClass().getSimpleName();
        }
        if (message.length() > MAX_LAST_ERROR_LENGTH) {
            return new String(message.toCharArray(), 0, MAX_LAST_ERROR_LENGTH);        }
        return message;
    }

    private void handleProcessingFailure(OutboxEvent event, Exception processingError) {
        String lastError = shortenMessage(processingError);

        if (OutboxErrorClassifier.isPermanent(processingError)) {
            repository.markFailed(event.getEventId(), lastError);

            log.warn(
                    "Outbox transition PENDING->FAILED eventId={}, eventType={}, aggregateType={}, attempt_count={}, errorClass={}, errorMessage={}",
                    event.getEventId(),
                    event.getEventType(),
                    event.getAggregateType(),
                    event.getAttemptCount(),
                    processingError.getClass().getSimpleName(),
                    lastError
            );

            log.error("Stack trace for permanently failed outbox event eventId={}, eventType={}, aggregateType={}, attempt_count={}",
                    event.getEventId(), event.getEventType(), event.getAggregateType(), event.getAttemptCount(), processingError);
        } else {
            int nextAttempt = event.getAttemptCount() + 1;

            OffsetDateTime nextRetryAt = backoffCalculator.computeNextRetryAt(OffsetDateTime.now(), nextAttempt);

            repository.markRetryableError(event.getEventId(), nextRetryAt, lastError);

            log.warn(
                    "Outbox retry scheduled eventId={}, eventType={}, aggregateType={}, attempt_count={}, next_retry_at={}, errorClass={}, errorMessage={}",
                    event.getEventId(),
                    event.getEventType(),
                    event.getAggregateType(),
                    nextAttempt,
                    nextRetryAt,
                    processingError.getClass().getSimpleName(),
                    lastError
            );
        }
    }
}