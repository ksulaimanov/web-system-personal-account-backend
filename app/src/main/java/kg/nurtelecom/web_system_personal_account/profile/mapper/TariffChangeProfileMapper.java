package kg.nurtelecom.web_system_personal_account.profile.mapper;

import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.TariffChangeRequestedPayload;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.TariffChangeDto;

public interface TariffChangeProfileMapper {

    TariffChangeDto mapToTariffChangeDto(OutboxEvent event,
                                         TariffChangeRequestedPayload payload,
                                         boolean inProgress);
}
