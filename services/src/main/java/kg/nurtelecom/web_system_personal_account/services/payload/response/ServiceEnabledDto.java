package kg.nurtelecom.web_system_personal_account.services.payload.response;

import java.math.BigDecimal;

public record ServiceEnabledDto(
        String id,
        String title,
        String subTitle,
        BigDecimal cost,
        Long categoryId
) {
}
