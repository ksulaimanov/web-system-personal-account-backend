package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import kg.nurtelecom.web_system_personal_account.common.scheduling.ScheduledJob;
import org.springframework.stereotype.Component;

@Component
public class OutboxJobRunner implements ScheduledJob {

    private final OutboxProcessorService processorService;

    public OutboxJobRunner(OutboxProcessorService processorService) {
        this.processorService = processorService;
    }

    @Override
    public String getJobNamePrefix() {
        return "OUTBOX";
    }

    @Override
    public void run() {
        processorService.processBatch();
    }
}
