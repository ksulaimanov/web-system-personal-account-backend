package kg.nurtelecom.web_system_personal_account.billing.adapter.profile;

import java.math.BigDecimal;

public record BillingBalance(
        BigDecimal amount,
        String currency) {
}
