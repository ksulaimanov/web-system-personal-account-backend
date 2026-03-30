package kg.nurtelecom.web_system_personal_account.job_processor.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.common.tariff_change.TariffChangeInfo;
import kg.nurtelecom.web_system_personal_account.common.tariff_change.TariffChangePort;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxStatus;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.TariffChangeRequestedPayload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxTariffChangeAdapter implements TariffChangePort {

    private static final String AGGREGATE_TYPE = "TARIFF_CHANGE";
    private static final List<OutboxStatus> ACTIVE_STATUSES = List.of(
            OutboxStatus.PENDING,
            OutboxStatus.FAILED
    );

    private final OutboxTariffChangeRepository repository;
    private final ObjectMapper objectMapper;

    @Override
    public Optional<TariffChangeInfo> findActiveTariffChange(UUID userId) {
        return repository
                .findFirstByAggregateTypeAndAggregateIdAndStatusInOrderByCreatedAtDesc(
                        AGGREGATE_TYPE, userId, ACTIVE_STATUSES
                )
                .flatMap(this::toTariffChangeInfo);
    }

    private Optional<TariffChangeInfo> toTariffChangeInfo(OutboxEvent event) {
        TariffChangeRequestedPayload payload = parsePayload(event);

        if (payload == null || payload.getTariffPlanId() == null) {
            log.warn("tariff change payload is missing or malformed: eventId={}, aggregateId={}",
                    event.getEventId(), event.getAggregateId());

            return Optional.empty();
        }

        String tariffId = payload.getTariffPlanId();
        var startedAt = event.getCreatedAt().toInstant();

        TariffChangeInfo info = switch (event.getStatus()) {
            case PENDING -> TariffChangeInfo.processing(tariffId, startedAt);
            case FAILED  -> TariffChangeInfo.failed(tariffId, startedAt, event.getLastError());
            case SUCCEEDED -> null;
        };

        return Optional.ofNullable(info);
    }

    private TariffChangeRequestedPayload parsePayload(OutboxEvent event) {
        try {
            return objectMapper.treeToValue(event.getPayload(), TariffChangeRequestedPayload.class);
        } catch (Exception ex) {
            log.warn("failed to parse TariffChangeRequestedPayload: eventId={}, exceptionType={}",
                    event.getEventId(), ex.getClass().getSimpleName());

            return null;
        }
    }
}