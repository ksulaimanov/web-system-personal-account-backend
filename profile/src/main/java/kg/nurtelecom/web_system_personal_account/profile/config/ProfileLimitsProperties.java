package kg.nurtelecom.web_system_personal_account.profile.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "profile.limits")
@Validated
public record ProfileLimitsProperties(

        int services,

        int transactions,

        int tickets
) {}
