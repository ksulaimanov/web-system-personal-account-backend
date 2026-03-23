package kg.nurtelecom.web_system_personal_account.profile.service;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffChangeStatusResponse;

import java.util.UUID;

public interface TariffChangeStatusService {
    TariffChangeStatusResponse getStatus(UUID operationId, UUID userId);
}
