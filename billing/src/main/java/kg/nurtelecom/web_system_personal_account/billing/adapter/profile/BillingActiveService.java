package kg.nurtelecom.web_system_personal_account.billing.adapter.profile;

import java.math.BigDecimal;

public record BillingActiveService(
        String id,
        String name,
        String description,
        BigDecimal price,
        String currency) {
}
