package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handlers;

import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventHandler;
import org.springframework.stereotype.Component;

@Component
public class BillingTariffChangeHandler implements OutboxEventHandler {

    @Override
    public String getEventType() {
        return OutboxEventType.TARIFF_CHANGE_REQUESTED.getValue();
    }

    @Override
    public void handleOutboxEvent(OutboxEvent event) {

    }
}