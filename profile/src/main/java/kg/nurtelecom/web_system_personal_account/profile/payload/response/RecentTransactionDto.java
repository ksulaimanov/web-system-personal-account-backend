package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kg.nurtelecom.web_system_personal_account.profile.enums.ProfileCurrency;

import java.math.BigDecimal;
import java.time.Instant;

public record RecentTransactionDto(
        @NotBlank
        String id,

        @NotNull
        @JsonFormat(
                shape = JsonFormat.Shape.STRING,
                pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'",
                timezone = "UTC"
        )
        Instant date,

        @NotBlank
        String description,

        @NotNull
        BigDecimal amount,

        @NotBlank
        ProfileCurrency currency,

        @NotBlank
        String status
) {}
