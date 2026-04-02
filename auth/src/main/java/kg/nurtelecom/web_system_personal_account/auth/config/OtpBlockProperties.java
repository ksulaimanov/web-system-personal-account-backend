package kg.nurtelecom.web_system_personal_account.auth.config;

import java.time.Duration;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "otp.block")
@Getter
@Setter
public class OtpBlockProperties {

    private List<BlockRule> rules;

    @Getter
    @Setter
    public static class BlockRule {
        private int attempts;
        private Duration duration;
    }
}
