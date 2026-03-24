package kg.nurtelecom.web_system_personal_account.services.payload.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record ServiceOperationDto(
        Long id,
        Long serviceId,
        UUID userId,
        boolean isEnabled,
        LocalDateTime creationDate
) {
}
