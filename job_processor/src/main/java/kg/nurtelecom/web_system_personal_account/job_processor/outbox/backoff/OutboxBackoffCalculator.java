package kg.nurtelecom.web_system_personal_account.job_processor.outbox.backoff;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;

public class OutboxBackoffCalculator {

    private final OutboxBackoffConfig backoffConfig;

    public OutboxBackoffCalculator(OutboxBackoffConfig backoffConfig) {
        this.backoffConfig = backoffConfig;
    }

    public OffsetDateTime computeNextRetryAt(OffsetDateTime now, int attemptCount) {
        long delaySeconds = computeDelaySeconds(attemptCount);
        return now.plus(delaySeconds, ChronoUnit.SECONDS);
    }

    private long computeDelaySeconds(int attemptCount) {
        if (backoffConfig.getMode() == BackoffMode.FIXED) {
            return backoffConfig.getBaseSeconds();
        }
        long delay = backoffConfig.getBaseSeconds() * (1L << Math.min(attemptCount, 30));
        return Math.min(delay, backoffConfig.getMaxSeconds());
    }
}

