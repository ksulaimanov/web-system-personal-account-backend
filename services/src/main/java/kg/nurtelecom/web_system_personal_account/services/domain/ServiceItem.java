package kg.nurtelecom.web_system_personal_account.services.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceItem(
        String id,
        String name,
        String description,
        BigDecimal price,
        String currency,
        String categoryId,
        boolean enabled,
        Long displayOrder,
        Long serviceId,
        Long userId,
        LocalDateTime creationDateTime
) {
}
