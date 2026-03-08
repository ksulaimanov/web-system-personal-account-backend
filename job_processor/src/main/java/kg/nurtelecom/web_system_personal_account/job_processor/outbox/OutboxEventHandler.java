package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

@FunctionalInterface
public interface OutboxEventHandler {
    void handleOutboxEvent(OutboxEvent outboxEvent) throws Exception;
}
