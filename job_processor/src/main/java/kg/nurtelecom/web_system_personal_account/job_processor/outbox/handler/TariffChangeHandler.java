package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.billing.adapter.BillingAdapter;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingBusinessException;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventHandler;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.PermanentOutboxException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TariffChangeHandler implements OutboxEventHandler {

    private final BillingAdapter billingAdapter;
    private final ObjectMapper objectMapper;

    public TariffChangeHandler(BillingAdapter billingAdapter, ObjectMapper objectMapper) {
        this.billingAdapter = billingAdapter;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getEventType() {
        return OutboxEventType.TARIFF_CHANGE_REQUESTED.getValue();
    }

    @Override
    public void handleOutboxEvent(OutboxEvent event) throws Exception {
        TariffChangeRequestedPayload payload = parsePayload(event);
        String pricePlanId = payload.getTariffPlanId();
        
        log.info("Processing tariff change, eventId={}, pricePlanId={}", event.getEventId(), pricePlanId);
        
        try {
            String ban = payload.getBan();
            applyTariffChange(ban, pricePlanId, event.getEventId());
        } catch (BillingBusinessException billingBusinessFailure) {
            throw new PermanentOutboxException(
                    billingBusinessFailure.getOutboxSanitizedMessage(),
                    billingBusinessFailure
            );
        }
    }

    private void applyTariffChange(String ban, String pricePlanId, UUID eventId) {
        billingAdapter.changeTariffPlan(ban, pricePlanId);

        log.info("Tariff changed successfully, eventId={}, pricePlanId={}",
                eventId, pricePlanId);
    }

    private TariffChangeRequestedPayload parsePayload(OutboxEvent event) {
        try {
            return objectMapper.treeToValue(event.getPayload(), TariffChangeRequestedPayload.class);
        } catch (Exception ex) {
            throw new PermanentOutboxException(
                    "Invalid payload for event " + event.getEventId(), ex);
        }
    }
}
