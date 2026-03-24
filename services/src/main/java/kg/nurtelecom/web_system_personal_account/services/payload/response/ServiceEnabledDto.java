package kg.nurtelecom.web_system_personal_account.services.payload.response;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record ServiceEnabledDto(

        @NotBlank
        String id,

        @NotBlank
        String title,

        String subTitle,

        BigDecimal cost,

        Long categoryId
) {
}
