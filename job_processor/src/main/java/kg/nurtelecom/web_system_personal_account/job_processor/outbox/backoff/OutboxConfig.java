package kg.nurtelecom.web_system_personal_account.job_processor.outbox.backoff;

import kg.nurtelecom.web_system_personal_account.common.scheduling.EnvProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OutboxConfig {

    @Bean
    public OutboxBackoffConfig outboxBackoffConfig(EnvProvider envProvider) {
        return new OutboxBackoffConfig(envProvider);
    }

    @Bean
    public OutboxBackoffCalculator outboxBackoffCalculator(OutboxBackoffConfig outboxBackoffConfig) {
        return new OutboxBackoffCalculator(outboxBackoffConfig);
    }
}
