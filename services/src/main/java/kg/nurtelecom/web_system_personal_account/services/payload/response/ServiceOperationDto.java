package kg.nurtelecom.web_system_personal_account.services.payload.response;

import java.time.LocalDateTime;

public record ServiceOperationDto(
        Long id,
        Long serviceId,
        Long userId,
        boolean isEnabled,
        LocalDateTime createDateTime
) {
}
