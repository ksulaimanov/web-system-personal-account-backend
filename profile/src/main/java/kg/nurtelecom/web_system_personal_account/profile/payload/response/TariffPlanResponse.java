package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import java.math.BigDecimal;

public record TariffPlanResponse(
        Long id,
        String name,
        String description,
        BigDecimal cost
) {
}
