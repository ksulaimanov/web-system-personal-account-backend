package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import kg.nurtelecom.web_system_personal_account.common.scheduling.EnvProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OutboxProcessorService {

    private static final Logger log = LoggerFactory.getLogger(OutboxProcessorService.class);
    private static final String JOB_NAME = "OUTBOX";

    private final OutboxEventRepository repository;
    private final EnvProvider envProvider;
    private final OutboxEventHandler eventHandler;
    private final String instanceId = UUID.randomUUID().toString();

    public OutboxProcessorService(OutboxEventRepository repository,
                                  EnvProvider envProvider,
                                  OutboxEventHandler eventHandler) {
        this.repository = repository;
        this.envProvider = envProvider;
        this.eventHandler = eventHandler;
    }

    public void processBatch() {
        long startedAt = System.currentTimeMillis();

        int selectedCount = 0;
        int processedCount = 0;
        int succeededCount = 0;
        int retryCount = 0;
        int failedCount = 0;

        MDC.put("instance_id", instanceId);
        try {
            log.info("outbox_job_start job_name={}", JOB_NAME);

            int batchSize = getBatchSize();
            List<OutboxEvent> candidates = repository.findEligible(batchSize);
            selectedCount = candidates.size();

            if (candidates.isEmpty()) {
                long durationMs = System.currentTimeMillis() - startedAt;
                log.info(
                        "outbox_job_finish job_name={} selected_count={} processed_count={} succeeded_count={} retry_count={} failed_count={} duration_ms={}",
                        JOB_NAME,
                        selectedCount,
                        processedCount,
                        succeededCount,
                        retryCount,
                        failedCount,
                        durationMs
                );
                return;
            }

            Duration lockDuration = getLockDuration();
            OffsetDateTime lockedUntil = OffsetDateTime.now().plus(lockDuration);
            List<OutboxEvent> toProcess = new ArrayList<>();

            for (OutboxEvent event : candidates) {
                int updated = repository.claim(event.getEventId(), lockedUntil);

                if (updated == 1) {
                    toProcess.add(event);
                    log.info(
                            "outbox_event_claim event_id={} event_type={} aggregate_type={} aggregate_id={} attempt_count={} claim_result=claimed",
                            event.getEventId(),
                            event.getEventType(),
                            event.getAggregateType(),
                            event.getAggregateId(),
                            event.getAttemptCount()
                    );
                } else {
                    log.info(
                            "outbox_event_claim event_id={} event_type={} aggregate_type={} aggregate_id={} attempt_count={} claim_result=skipped",
                            event.getEventId(),
                            event.getEventType(),
                            event.getAggregateType(),
                            event.getAggregateId(),
                            event.getAttemptCount()
                    );
                }
            }

            for (OutboxEvent event : toProcess) {
                try {
                    eventHandler.handleOutboxEvent(event);
                    repository.markSucceeded(event.getEventId());

                    processedCount++;
                    succeededCount++;

                    log.info(
                            "outbox_event_result event_id={} event_type={} aggregate_type={} aggregate_id={} attempt_count={} result=SUCCEEDED",
                            event.getEventId(),
                            event.getEventType(),
                            event.getAggregateType(),
                            event.getAggregateId(),
                            event.getAttemptCount()
                    );
                } catch (Exception exception) {
                    OffsetDateTime nextRetry = OffsetDateTime.now().plus(Duration.ofMinutes(3));
                    repository.markRetryableError(event.getEventId(), nextRetry, exception.getMessage());

                    processedCount++;
                    retryCount++;

                    log.warn(
                            "outbox_event_result event_id={} event_type={} aggregate_type={} aggregate_id={} attempt_count={} result=RETRY next_retry_at={} error_class={} error_message={}",
                            event.getEventId(),
                            event.getEventType(),
                            event.getAggregateType(),
                            event.getAggregateId(),
                            event.getAttemptCount(),
                            nextRetry,
                            exception.getClass().getSimpleName(),
                            exception.getMessage()
                    );
                }
            }

            long durationMs = System.currentTimeMillis() - startedAt;
            log.info(
                    "outbox_job_finish job_name={} selected_count={} processed_count={} succeeded_count={} retry_count={} failed_count={} duration_ms={}",
                    JOB_NAME,
                    selectedCount,
                    processedCount,
                    succeededCount,
                    retryCount,
                    failedCount,
                    durationMs
            );
        } finally {
            MDC.remove("instance_id");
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