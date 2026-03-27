package kg.nurtelecom.web_system_personal_account.job_processor.outbox.backoff;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "outbox.backoff")
public class OutboxBackoffProperties {

    @NotNull
    private BackoffMode mode;

    @Min(1)
    private int baseSeconds;

    @Min(1)
    private int maxSeconds;
}


