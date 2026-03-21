package kg.nurtelecom.web_system_personal_account.profile.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxStatus;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.TariffChangeRequestedPayload;
import kg.nurtelecom.web_system_personal_account.profile.enums.TariffChangeRequestStatus;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffChangeStatusResponse;
import kg.nurtelecom.web_system_personal_account.profile.repository.TariffChangeStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class TariffChangeStatusService {

    private final TariffChangeStatusRepository tariffChangeStatusRepository;
    private final ObjectMapper objectMapper;

    public TariffChangeStatusResponse getStatus(UUID operationId, UUID userId) {
        OutboxEvent outboxEvent = this.tariffChangeStatusRepository
                .findByEventIdAndAggregateId(operationId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND,
                        "Операция не найдена"
                ));

        TariffChangeRequestedPayload payload = this.parsePayload(outboxEvent);

        return new TariffChangeStatusResponse(
                outboxEvent.getEventId(),
                this.mapStatus(outboxEvent.getStatus()).name(),
                payload == null ? null : payload.getPricePlanId(),
                outboxEvent.getCreatedAt(),
                OutboxStatus.FAILED.equals(outboxEvent.getStatus())
                        ? outboxEvent.getLastError()
                        : null
        );
    }

    private TariffChangeRequestedPayload parsePayload(OutboxEvent outboxEvent) {
        try {
            return this.objectMapper.readValue(
                    outboxEvent.getPayload(),
                    TariffChangeRequestedPayload.class
            );
        } catch (Exception exception) {
            return null;
        }
    }

    private TariffChangeRequestStatus mapStatus(OutboxStatus status) {
        return switch (status) {
            case PENDING -> TariffChangeRequestStatus.PROCESSING;
            case SUCCEEDED -> TariffChangeRequestStatus.SUCCEEDED;
            case FAILED -> TariffChangeRequestStatus.FAILED;
        };
    }
}