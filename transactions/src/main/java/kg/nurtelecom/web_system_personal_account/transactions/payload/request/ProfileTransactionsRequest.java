package kg.nurtelecom.web_system_personal_account.transactions.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import kg.nurtelecom.web_system_personal_account.transactions.payload.validation.ValidTransactionsDateRange;


@ValidTransactionsDateRange
public record ProfileTransactionsRequest(
        @NotBlank
        @Pattern(
                regexp = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}",
                message = "startDate must be in format yyyy-MM-dd HH:mm:ss"
        )
        String startDate,

        @NotBlank
        @Pattern(
                regexp = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}",
                message = "endDate must be in format yyyy-MM-dd HH:mm:ss"
        )
        String endDate
) {
}
