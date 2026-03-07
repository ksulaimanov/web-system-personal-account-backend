package kg.nurtelecom.web_system_personal_account.common.scheduling;

import org.springframework.stereotype.Component;

@Component
public class SystemEnvProvider implements EnvProvider {

    @Override
    public String getEnv(String key) {
        return System.getenv(key);
    }

    @Override
    public int parseIntFromEnv(String key, int defaultValue) {
        String value = getEnv(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            int parsedValue = Integer.parseInt(value.trim());
            return parsedValue;
        } catch (NumberFormatException numberFormatException) {
            return defaultValue;
        }
    }

    @Override
    public long parseLongFromEnv(String key, long defaultValue) {
        String value = getEnv(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            long parsedValue = Long.parseLong(value.trim());
            return parsedValue;
        } catch (NumberFormatException numberFormatException) {
            return defaultValue;
        }
    }

    @Override
    public int parsePositiveIntFromEnv(String key, int defaultValue) {
        int parsedValue = parseIntFromEnv(key, defaultValue);
        if (parsedValue <= 0) {
            return defaultValue;
        }
        return parsedValue;
    }
}
