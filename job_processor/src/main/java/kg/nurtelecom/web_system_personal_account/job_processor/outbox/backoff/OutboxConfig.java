package kg.nurtelecom.web_system_personal_account.job_processor.outbox.backoff;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(OutboxBackoffProperties.class)
public class OutboxConfig {

    @Bean
    public OutboxBackoffCalculator outboxBackoffCalculator(OutboxBackoffProperties properties) {
        return new OutboxBackoffCalculator(new OutboxBackoffConfig(properties));
    }
}
