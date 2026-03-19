package kg.nurtelecom.web_system_personal_account.profile.mapper;

import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.TariffChangeRequestedPayload;
import kg.nurtelecom.web_system_personal_account.profile.enums.TariffChangeStatus;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.TariffChangeDto;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DefaultTariffChangeProfileMapper implements TariffChangeProfileMapper {

    @Override
    public TariffChangeDto mapToTariffChangeDto(OutboxEvent event,
                                                TariffChangeRequestedPayload payload,
                                                boolean inProgress) {
        if (event == null || payload == null || event.getCreatedAt() == null) {
            return null;
        }
        TariffChangeStatus tariffChangeStatus = inProgress
                ? TariffChangeStatus.PROCESSING
                : TariffChangeStatus.FAILED;
        String requestedTariffId = payload.getPricePlanId();
        Instant startedAt = event.getCreatedAt().toInstant();
        String lastError = event.getLastError();
        return new TariffChangeDto(tariffChangeStatus, requestedTariffId, startedAt, lastError);
    }
}
