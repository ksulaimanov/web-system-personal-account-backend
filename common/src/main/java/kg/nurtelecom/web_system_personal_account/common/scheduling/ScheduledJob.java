package kg.nurtelecom.web_system_personal_account.common.scheduling;

/**
 * Контракт периодической задачи для Job Runner Infrastructure
 * Префикс задаёт переменные окружения: {prefix}_JOB_ENABLED, {prefix}_CRON
 */
public interface ScheduledJob {

    String getJobNamePrefix();
    void run();
}
