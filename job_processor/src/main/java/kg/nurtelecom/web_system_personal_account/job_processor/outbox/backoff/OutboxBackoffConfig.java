package kg.nurtelecom.web_system_personal_account.job_processor.outbox.backoff;

public class OutboxBackoffConfig {

    private final BackoffMode mode;
    private final int baseSeconds;
    private final int maxSeconds;

    public OutboxBackoffConfig(OutboxBackoffProperties properties) {
        this.mode = properties.getMode();
        this.baseSeconds = properties.getBaseSeconds();
        this.maxSeconds = properties.getMaxSeconds();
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
}
