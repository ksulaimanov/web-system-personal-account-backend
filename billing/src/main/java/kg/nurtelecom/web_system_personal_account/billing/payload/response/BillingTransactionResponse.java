package kg.nurtelecom.web_system_personal_account.billing.payload.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record BillingTransactionResponse(
        Long id,
        String title,
        String description,
        String type,
        Long amount,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createDateTime
) {
}
