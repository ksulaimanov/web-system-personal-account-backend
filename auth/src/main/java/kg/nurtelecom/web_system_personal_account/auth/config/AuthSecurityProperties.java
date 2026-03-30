package kg.nurtelecom.web_system_personal_account.auth.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "auth.security")
public class AuthSecurityProperties {

    private List<String> publicPaths = new ArrayList<>();
}
