package kg.nurtelecom.web_system_personal_account.job_processor.outbox.backoff;

import kg.nurtelecom.web_system_personal_account.common.scheduling.EnvProvider;

import java.util.Locale;

public class OutboxBackoffConfig {

    private static final int DEFAULT_BASE_SECONDS = 60;
    private static final int DEFAULT_MAX_SECONDS = 3600;

    private final BackoffMode mode;
    private final int baseSeconds;
    private final int maxSeconds;

    public OutboxBackoffConfig(EnvProvider envProvider) {
        this.mode = parseMode(envProvider.getEnv("OUTBOX_BACKOFF_MODE"));
        this.baseSeconds = envProvider.parsePositiveIntFromEnv("OUTBOX_BACKOFF_BASE_SECONDS", DEFAULT_BASE_SECONDS);
        this.maxSeconds = envProvider.parsePositiveIntFromEnv("OUTBOX_BACKOFF_MAX_SECONDS", DEFAULT_MAX_SECONDS);
    }

    public BackoffMode getMode() {
        return mode;
    }

    public int getBaseSeconds() {
        return baseSeconds;
    }

    public int getMaxSeconds() {
        return maxSeconds;
    }

    private static BackoffMode parseMode(String value) {
        if (value == null || value.isBlank()) {
            return BackoffMode.FIXED;
        }
        String trimmed = value.trim().toLowerCase(Locale.ROOT);
        if ("exponential".equals(trimmed)) {
            return BackoffMode.EXPONENTIAL;
        }
        return BackoffMode.FIXED;
    }
}
