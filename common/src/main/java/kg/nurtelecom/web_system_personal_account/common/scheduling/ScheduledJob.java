package kg.nurtelecom.web_system_personal_account.common.scheduling;

public interface ScheduledJob {

    String getJobNamePrefix();
    void run();
}
