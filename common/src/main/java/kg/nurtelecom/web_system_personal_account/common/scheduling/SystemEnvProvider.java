package kg.nurtelecom.web_system_personal_account.common.scheduling;

import org.springframework.stereotype.Component;

@Component
public class SystemEnvProvider implements EnvProvider {

    @Override
    public String getEnv(String key) {
        return System.getenv(key);
    }
}
