package kg.nurtelecom.web_system_personal_account.job_processor.outbox.backoff;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(OutboxBackoffProperties.class)
public class OutboxConfig {

    @Bean
    public OutboxBackoffConfig outboxBackoffConfig(OutboxBackoffProperties properties) {
        return new OutboxBackoffConfig(properties);
    }

    @Bean
    public OutboxBackoffCalculator outboxBackoffCalculator(OutboxBackoffConfig outboxBackoffConfig) {
        return new OutboxBackoffCalculator(outboxBackoffConfig);
    }
}
