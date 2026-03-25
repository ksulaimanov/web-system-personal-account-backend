package kg.nurtelecom.web_system_personal_account.billing.payload.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record BillingServiceOperationResponse(
        Long id,
        Long serviceId,
        UUID userId,
        boolean isEnabled,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime creationDateTime
) {
}
