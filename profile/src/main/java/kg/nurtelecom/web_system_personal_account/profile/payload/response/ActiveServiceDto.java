package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import jakarta.validation.constraints.NotBlank;
import kg.nurtelecom.web_system_personal_account.profile.enums.ProfileCurrency;

import java.math.BigDecimal;

public record ActiveServiceDto(

        @NotBlank
        String id,

        @NotBlank
        String name,

        String description,

        BigDecimal price,

        ProfileCurrency currency
) {
}
