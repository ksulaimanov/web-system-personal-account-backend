package kg.nurtelecom.web_system_personal_account.job_processor.outbox.backoff;

import lombok.Getter;

@Getter
public class OutboxBackoffConfig {

    private final BackoffMode mode;
    private final int baseSeconds;
    private final int maxSeconds;

    public OutboxBackoffConfig(OutboxBackoffProperties properties) {
        this.mode = properties.getMode();
        this.baseSeconds = properties.getBaseSeconds();
        this.maxSeconds = properties.getMaxSeconds();
    }

}
