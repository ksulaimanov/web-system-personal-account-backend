package kg.nurtelecom.web_system_personal_account.profile.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxStatus;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.TariffChangeRequestedPayload;
import kg.nurtelecom.web_system_personal_account.profile.enums.TariffChangeStatus;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffChangeStatusResponse;
import kg.nurtelecom.web_system_personal_account.profile.repository.TariffChangeStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class TariffChangeStatusServiceDefault implements TariffChangeStatusService {

    private final TariffChangeStatusRepository tariffChangeStatusRepository;
    private final ObjectMapper objectMapper;

    @Override
    public TariffChangeStatusResponse getStatus(UUID operationId, UUID userId) {
        OutboxEvent outboxEvent = tariffChangeStatusRepository
                .findByEventIdAndAggregateId(operationId, userId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Операция не найдена"));

        TariffChangeRequestedPayload payload = parsePayload(outboxEvent);

        return new TariffChangeStatusResponse(
                outboxEvent.getEventId(),
                mapStatus(outboxEvent.getStatus()).name(),
                payload == null ? null : String.valueOf(payload.getTariffPlanId()),
                outboxEvent.getCreatedAt(),
                OutboxStatus.FAILED.equals(outboxEvent.getStatus()) ? outboxEvent.getLastError() : null
        );
    }

    private TariffChangeRequestedPayload parsePayload(OutboxEvent event) {
        try {
            return objectMapper.treeToValue(event.getPayload(), TariffChangeRequestedPayload.class);
        } catch (Exception e) {
            return null;
        }
    }

    private TariffChangeStatus mapStatus(OutboxStatus status) {
        return switch (status) {
            case PENDING   -> TariffChangeStatus.PROCESSING;
            case SUCCEEDED -> TariffChangeStatus.SUCCEEDED;
            case FAILED    -> TariffChangeStatus.FAILED;
        };
    }
}
