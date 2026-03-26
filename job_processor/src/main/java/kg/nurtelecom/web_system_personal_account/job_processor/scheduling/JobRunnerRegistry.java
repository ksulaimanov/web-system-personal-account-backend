package kg.nurtelecom.web_system_personal_account.job_processor.scheduling;

import jakarta.annotation.PostConstruct;
import kg.nurtelecom.web_system_personal_account.common.scheduling.ScheduledJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JobRunnerRegistry {

    private final TaskScheduler taskScheduler;
    private final List<ScheduledJob> jobs;
    private final Environment springEnvironment;
    private Map<String, Object> locksByJobPrefix;

    public JobRunnerRegistry(TaskScheduler taskScheduler, List<ScheduledJob> jobs, Environment springEnvironment) {
        this.taskScheduler = taskScheduler;
        this.jobs = jobs;
        this.springEnvironment = springEnvironment;
    }

    @PostConstruct
    public void registerEnabledJobs() {
        if (jobs == null) {
            return;
        }
        if (locksByJobPrefix == null) {
            locksByJobPrefix = new ConcurrentHashMap<>();
        }
        for (ScheduledJob job : jobs) {
            registerJobIfEnabled(job);
        }
    }

    private void registerJobIfEnabled(ScheduledJob job) {
        String cronExpression = getCronIfEnabled(job);
        if (cronExpression == null) {
            return;
        }
        scheduleJob(job, cronExpression);
    }

    private boolean isEnabled(ScheduledJob job) {
        String enabledEnvKey = job.getJobNamePrefix() + "_JOB_ENABLED";
        String enabledValue = springEnvironment.getProperty(enabledEnvKey);
        if (enabledValue == null) {
            return false;
        }
        return enabledValue.equalsIgnoreCase("true");
    }

    private String getCron(ScheduledJob job) {
        String cronEnvKey = job.getJobNamePrefix() + "_CRON";
        return springEnvironment.getProperty(cronEnvKey);
    }

    private String getCronIfEnabled(ScheduledJob job) {
        String result = null;
        if (isEnabled(job)) {
            String cron = getCron(job);
            if (cron != null && !cron.isBlank()) {
                result = cron;
            }
        }
        return result;
    }

    private void runJobAndLog(ScheduledJob job) {
        Logger log = LoggerFactory.getLogger(job.getClass());
        String jobDisplayName = job.getJobNamePrefix() + " job";
        long startTimeMillis = System.currentTimeMillis();

        log.info("{}: начало выполнения", jobDisplayName);
        try {
            job.run();
            long durationMillis = System.currentTimeMillis() - startTimeMillis;
            log.info("{}: завершено успешно, длительность {} мс", jobDisplayName, durationMillis);
        } catch (Exception error) {
            long durationMillis = System.currentTimeMillis() - startTimeMillis;
            log.error("{}: ошибка за {} мс, тип: {}", jobDisplayName, durationMillis,
                    error.getClass().getSimpleName(), error);
        }
    }

    private void runWithGuardAndLog(ScheduledJob job) {
        String jobPrefix = job.getJobNamePrefix();
        Object jobLock = getLock(jobPrefix);
        synchronized (jobLock) {
            runJobAndLog(job);
        }
    }

    private Object getLock(String jobPrefix) {
        return locksByJobPrefix.computeIfAbsent(jobPrefix, key -> new Object());
    }

    private void scheduleJob(ScheduledJob job, String cronExpression) {
        Runnable runnable = () -> runWithGuardAndLog(job);
        CronTrigger trigger = new CronTrigger(cronExpression);
        taskScheduler.schedule(runnable, trigger);
    }
}
