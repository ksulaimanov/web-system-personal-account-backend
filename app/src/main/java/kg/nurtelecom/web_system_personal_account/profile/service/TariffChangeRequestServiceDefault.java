package kg.nurtelecom.web_system_personal_account.profile.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventRepository;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxStatus;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.OutboxEventType;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.TariffChangeRequestedPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TariffChangeRequestServiceDefault implements TariffChangeRequestService {

    private static final String TARIFF_CHANGE_AGGREGATE_TYPE = "TARIFF_CHANGE";

    private final AuthUserRepository authUserRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public UUID initiateTariffChange(UUID userId, String tariffId) {
        String billingAccountId = resolveBillingAccountId(userId);

        TariffChangeRequestedPayload payload = buildPayload(billingAccountId, tariffId);
        String serializedPayload = serializePayload(payload);

        OutboxEvent outboxEvent = buildOutboxEvent(userId, serializedPayload);
        return saveOutboxEvent(outboxEvent).getEventId();
    }

    private String resolveBillingAccountId(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("userId must not be null");
        }

        AuthUserEntity userEntity = authUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String billingAccountId = userEntity.getBillingAccountId();
        if (billingAccountId == null || billingAccountId.isBlank()) {
            throw new IllegalStateException("billingAccountId must be present");
        }

        return billingAccountId;
    }

    private TariffChangeRequestedPayload buildPayload(String billingAccountId, String tariffId) {
        TariffChangeRequestedPayload payload = new TariffChangeRequestedPayload();
        payload.setBan(billingAccountId);
        payload.setPricePlanId(tariffId);
        return payload;
    }

    private String serializePayload(TariffChangeRequestedPayload payload) {
        try {
            return this.objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize tariff change payload", exception);
        }
    }

    private OutboxEvent buildOutboxEvent(UUID userId, String serializedPayload) {
        OutboxEvent event = new OutboxEvent();
        event.setAggregateType(TARIFF_CHANGE_AGGREGATE_TYPE);
        event.setAggregateId(userId);
        event.setEventType(OutboxEventType.TARIFF_CHANGE_REQUESTED.getValue());
        event.setPayload(serializedPayload);
        event.setStatus(OutboxStatus.PENDING);
        return event;
    }

    private OutboxEvent saveOutboxEvent(OutboxEvent event) {
        return this.outboxEventRepository.save(event);
    }
}

