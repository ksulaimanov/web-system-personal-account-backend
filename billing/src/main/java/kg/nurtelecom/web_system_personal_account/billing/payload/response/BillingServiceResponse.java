package kg.nurtelecom.web_system_personal_account.billing.payload.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record BillingServiceResponse(
        Long id,
        String title,
        String subTitle,
        Long cost,
        Long categoryId,
        Long displayOrder,
        Long serviceId,
        Long userId,
        boolean isEnabled,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime creationDateTime
) {
}
