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
        String value = getTrimmedEnvOrNull(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Override
    public long parseLongFromEnv(String key, long defaultValue) {
        String value = getTrimmedEnvOrNull(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private String getTrimmedEnvOrNull(String key) {
        String value = getEnv(key);
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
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
