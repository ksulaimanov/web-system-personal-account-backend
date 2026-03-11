package kg.nurtelecom.web_system_personal_account.common.scheduling;

public interface EnvProvider {
    String getEnv(String key);

    int parseIntFromEnv(String key, int defaultValue);

    long parseLongFromEnv(String key, long defaultValue);

    int parsePositiveIntFromEnv(String key, int defaultValue);
}
