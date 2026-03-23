package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import java.math.BigDecimal;

public record TariffDto(
        String id,
        String name,
        String description,
        BigDecimal cost,
        String nextChargeDate
) {
}
