package kg.nurtelecom.web_system_personal_account.billing.adapter.profile.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration("billingProfileConfig")
@EnableConfigurationProperties(ProfileLimitsProperties.class)
public class ProfileConfig {
}
