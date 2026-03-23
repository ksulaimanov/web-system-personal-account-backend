package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TariffChangeStatusResponse(
        UUID operationId,
        String status,
        String requestedTariffId,
        OffsetDateTime startedAt,
        String lastError
) {
}