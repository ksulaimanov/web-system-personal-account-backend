package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.enums.TariffChangeStatus;

public record TariffChangeResponse(
        UUID operationId,
        TariffChangeStatus status
) {}