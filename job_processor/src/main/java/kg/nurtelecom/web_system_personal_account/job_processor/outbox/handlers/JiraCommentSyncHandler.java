package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handlers;

import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventHandler;
import org.springframework.stereotype.Component;

@Component
public class JiraCommentSyncHandler implements OutboxEventHandler {

    @Override
    public String getEventType() {
        return "comment.sync_to_jira";
    }

    @Override
    public void handleOutboxEvent(OutboxEvent event) {

    }
}