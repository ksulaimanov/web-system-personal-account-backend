package kg.nurtelecom.web_system_personal_account.billing.payload.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record BillingServiceOperationResponse(
        Long id,
        Long serviceId,
        Long userId,
        @JsonProperty("is_enabled")
        boolean isEnabled,

        @JsonFormat(pattern = "yyyy-MM-dd['T'HH:mm:ss][ HH:mm:ss]")
        LocalDateTime createDateTime
) {
}
