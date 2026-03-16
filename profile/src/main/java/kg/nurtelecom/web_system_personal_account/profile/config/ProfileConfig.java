package kg.nurtelecom.web_system_personal_account.profile.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ProfileLimitsProperties.class)
public class ProfileConfig {
}
