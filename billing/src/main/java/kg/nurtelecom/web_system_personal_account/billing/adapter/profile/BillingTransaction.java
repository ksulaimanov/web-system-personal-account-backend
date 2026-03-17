package kg.nurtelecom.web_system_personal_account.billing.adapter.profile;

import java.math.BigDecimal;
import java.time.Instant;

public record BillingTransaction(
        String id,
        Instant occurredAt,
        String description,
        BigDecimal amount,
        String currency,
        String status) {
}
