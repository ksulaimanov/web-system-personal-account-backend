package kg.nurtelecom.web_system_personal_account.common.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Component
public class JobRunnerRegistry {

    private final TaskScheduler taskScheduler;
    private final List<ScheduledJob> jobs;
    private final Environment environment;
    private Map<String, Object> locksByJobPrefix;

    public JobRunnerRegistry(TaskScheduler taskScheduler, List<ScheduledJob> jobs, Environment environment) {
        this.taskScheduler = taskScheduler;
        this.jobs = jobs;
        this.environment = environment;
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
        String enabledValue = environment.getProperty(enabledEnvKey);
        if (enabledValue == null) {
            return false;
        }
        boolean enabled = enabledValue.equalsIgnoreCase("true");
        return enabled;
    }

    private String getCron(ScheduledJob job) {
        String cronEnvKey = job.getJobNamePrefix() + "_CRON";
        String cronExpression = environment.getProperty(cronEnvKey);
        return cronExpression;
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
        Logger logger = LoggerFactory.getLogger(job.getClass());
        String jobDisplayName = job.getJobNamePrefix() + " job";
        long startTimeMillis = System.currentTimeMillis();

        logger.info("{}: начало выполнения", jobDisplayName);
        try {
            job.run();
            long durationMillis = System.currentTimeMillis() - startTimeMillis;
            logger.info("{}: завершено успешно, длительность {} мс", jobDisplayName, durationMillis);
        } catch (Throwable error) {
            long durationMillis = System.currentTimeMillis() - startTimeMillis;
            logger.error("{}: ошибка за {} мс, тип: {}", jobDisplayName, durationMillis,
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
        return locksByJobPrefix.computeIfAbsent(jobPrefix, new Function<String, Object>() {
            @Override
            public Object apply(String key) {
                return new Object();
            }
        });
    }

    private void scheduleJob(ScheduledJob job, String cronExpression) {
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                runWithGuardAndLog(job);
            }
        };
        CronTrigger trigger = new CronTrigger(cronExpression);
        taskScheduler.schedule(runnable, trigger);
    }
}