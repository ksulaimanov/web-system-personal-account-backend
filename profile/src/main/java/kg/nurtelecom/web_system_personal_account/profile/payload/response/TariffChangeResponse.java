package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import kg.nurtelecom.web_system_personal_account.profile.enums.TariffChangeStatus;

import java.util.UUID;

public record TariffChangeResponse(
        UUID operationId,
        TariffChangeStatus status
) {}