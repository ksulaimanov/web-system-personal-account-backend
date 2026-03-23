package kg.nurtelecom.web_system_personal_account.profile.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import kg.nurtelecom.web_system_personal_account.auth.service.AuthUserService;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventRepository;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxStatus;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.OutboxEventType;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.TariffChangeRequestedPayload;
import kg.nurtelecom.web_system_personal_account.profile.exception.TariffChangeAlreadyInProgressException;
import lombok.RequiredArgsConstructor;
import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TariffChangeRequestServiceDefault implements TariffChangeRequestService {

    private static final String TARIFF_CHANGE_AGGREGATE_TYPE = "TARIFF_CHANGE";
    private static final String UNIQUE_CONSTRAINT_SQL_STATE = "23505";
    private static final String ACTIVE_PENDING_OUTBOX_CONSTRAINT = "uq_events_outbox_tariff_change_pending";

    private final AuthUserService authUserService;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public UUID initiateTariffChange(UUID userId, String tariffId) {
        String ban = authUserService.getBanByUserId(userId);

        TariffChangeRequestedPayload payload = buildPayload(ban, tariffId);

        OutboxEvent outboxEvent = buildOutboxEvent(userId, payload);

        return saveOutboxEvent(outboxEvent).getEventId();
    }

    private TariffChangeRequestedPayload buildPayload(String ban, String tariffId) {
        TariffChangeRequestedPayload payload = new TariffChangeRequestedPayload();

        payload.setBan(ban);
        payload.setTariffPlanId(tariffId);

        return payload;
    }

    private OutboxEvent buildOutboxEvent(UUID userId, TariffChangeRequestedPayload payload) {
        OutboxEvent event = new OutboxEvent();

        event.setAggregateType(TARIFF_CHANGE_AGGREGATE_TYPE);
        event.setAggregateId(userId);
        event.setEventType(OutboxEventType.TARIFF_CHANGE_REQUESTED.getValue());
        event.setPayload(objectMapper.valueToTree(payload));
        event.setStatus(OutboxStatus.PENDING);

        return event;
    }

    private OutboxEvent saveOutboxEvent(OutboxEvent event) {
        try {
            return outboxEventRepository.saveAndFlush(event);
        } catch (DataIntegrityViolationException dive) {
            if (isActivePendingOutboxConstraintViolation(dive)) {
                throw new TariffChangeAlreadyInProgressException(dive);
            }
            throw dive;
        }
    }

    private boolean isActivePendingOutboxConstraintViolation(Throwable throwable) {
        Throwable current = throwable;

        while (current != null) {
            if (current instanceof PSQLException p) {
                if (!UNIQUE_CONSTRAINT_SQL_STATE.equals(p.getSQLState())) {
                    return false;
                }

                ServerErrorMessage error = p.getServerErrorMessage();

                return error != null && ACTIVE_PENDING_OUTBOX_CONSTRAINT.equals(error.getConstraint());
            }
            current = current.getCause();
        }
        return false;
    }
}
