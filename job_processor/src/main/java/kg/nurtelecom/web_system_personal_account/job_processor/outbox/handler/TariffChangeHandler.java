package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import kg.nurtelecom.web_system_personal_account.billing.adapter.BillingAdapter;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingBusinessException;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventHandler;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.PermanentOutboxException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TariffChangeHandler implements OutboxEventHandler {

    private static final Logger log = LoggerFactory.getLogger(TariffChangeHandler.class);

    private final BillingAdapter billingAdapter;
    private final ObjectMapper objectMapper;

    public TariffChangeHandler(BillingAdapter billingAdapter, ObjectMapper objectMapper) {
        this.billingAdapter = billingAdapter;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getEventType() {
        return OutboxEventType.SUPPORTED_EVENT_TYPE.getValue();
    }

    @Override
    public void handleOutboxEvent(OutboxEvent event) throws Exception {

        if (!OutboxEventType.SUPPORTED_EVENT_TYPE.getValue().equals(event.getEventType())) {
            log.warn("Unsupported event type, eventId={}, eventType={}",
                    event.getEventId(), event.getEventType());
            throw new PermanentOutboxException(
                    "Unsupported event type: " + event.getEventType());
        }

        TariffChangeRequestedPayload payload = parsePayload(event);
        String ban = payload.getBan();
        String pricePlanId = payload.getPricePlanId();

        log.info("Processing tariff change, eventId={}, pricePlanId={}",
                event.getEventId(), pricePlanId);

        try {
            applyTariffChangeIfNeeded(ban, pricePlanId, event.getEventId());
        } catch (BillingBusinessException billingBusinessFailure) {
            throw new PermanentOutboxException(
                    billingBusinessFailure.getOutboxSanitizedMessage(),
                    billingBusinessFailure
            );
        }
    }

    private void applyTariffChangeIfNeeded(String ban, String pricePlanId, UUID eventId) {
        String currentPricePlan = billingAdapter.getCurrentPricePlan(ban);
        if (pricePlanId.equals(currentPricePlan)) {
            log.info("Tariff already up to date, skipping, eventId={}, pricePlanId={}",
                    eventId, pricePlanId);
            return;
        }

        billingAdapter.changePricePlan(ban, pricePlanId);
        log.info("Tariff changed successfully, eventId={}, pricePlanId={}",
                eventId, pricePlanId);
    }

    private TariffChangeRequestedPayload parsePayload(OutboxEvent event) {
        try {
            return objectMapper.readValue(event.getPayload(), TariffChangeRequestedPayload.class);
        } catch (Exception e) {
            throw new PermanentOutboxException(
                    "Invalid payload for event " + event.getEventId(), e);
        }
    }
}
