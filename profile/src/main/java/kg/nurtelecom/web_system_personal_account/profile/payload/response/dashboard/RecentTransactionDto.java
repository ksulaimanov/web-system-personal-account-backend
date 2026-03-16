package kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

public record RecentTransactionDto(
        @NotBlank
        String id,

        @NotNull
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        Instant date,

        @NotBlank
        String description,

        @NotNull
        BigDecimal amount,

        @NotBlank
        String currency,

        @NotBlank
        String status
) {}
