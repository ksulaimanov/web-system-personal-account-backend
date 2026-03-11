package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

public interface OutboxEventHandler {

    String getEventType();

    void handleOutboxEvent(OutboxEvent outboxEvent) throws Exception;
}
