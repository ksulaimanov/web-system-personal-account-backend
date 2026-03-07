package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import kg.nurtelecom.web_system_personal_account.common.scheduling.EnvProvider;
import org.springframework.stereotype.Service;

@Service
public class OutboxProcessorService {

    private final OutboxEventRepository repository;
    private final EnvProvider envProvider;

    public OutboxProcessorService(OutboxEventRepository repository, EnvProvider envProvider) {
        this.repository = repository;
        this.envProvider = envProvider;
    }

    public void processBatch() {
    }

    private int getBatchSize() {
        String batchSizeEnv = envProvider.getEnv("OUTBOX_BATCH_SIZE");
        int result = 20;
        if (batchSizeEnv != null && !batchSizeEnv.isBlank()) {
            try {
                result = Integer.parseInt(batchSizeEnv.trim());
        } catch (NumberFormatException numberFormatException) {
            }
        }
        return result;
    }
}