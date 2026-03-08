package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import org.springframework.stereotype.Component;

@Component
public class StubOutboxEventHandler implements OutboxEventHandler {
    @Override
    public void handleOutboxEvent(OutboxEvent outboxEvent) {

    }
}
