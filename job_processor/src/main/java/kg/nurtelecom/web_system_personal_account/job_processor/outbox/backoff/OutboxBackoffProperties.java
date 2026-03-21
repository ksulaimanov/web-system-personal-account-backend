package kg.nurtelecom.web_system_personal_account.job_processor.outbox.backoff;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "outbox.backoff")
@Validated
public class OutboxBackoffProperties {

    @NotNull
    private BackoffMode mode;

    @Min(1)
    private int baseSeconds;

    @Min(1)
    private int maxSeconds;

    public BackoffMode getMode() {
        return mode;
    }

    public void setMode(BackoffMode mode) {
        this.mode = mode;
    }

    public int getBaseSeconds() {
        return baseSeconds;
    }

    public void setBaseSeconds(int baseSeconds) {
        this.baseSeconds = baseSeconds;
    }

    public int getMaxSeconds() {
        return maxSeconds;
    }

    public void setMaxSeconds(int maxSeconds) {
        this.maxSeconds = maxSeconds;
    }
}
