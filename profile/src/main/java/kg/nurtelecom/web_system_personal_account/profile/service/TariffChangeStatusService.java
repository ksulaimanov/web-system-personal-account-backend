package kg.nurtelecom.web_system_personal_account.profile.service;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffChangeStatusResponse;

public interface TariffChangeStatusService {
    TariffChangeStatusResponse getStatus(UUID operationId, UUID userId);
}
