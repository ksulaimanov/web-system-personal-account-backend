package kg.nurtelecom.web_system_personal_account.transactions.payload.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RecentTransactionsDto(
        @NotBlank
        String id,

        @NotNull
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime date,

        @NotBlank
        String description,

        @NotNull
        BigDecimal amount,

        @NotBlank
        String status
) {
}
