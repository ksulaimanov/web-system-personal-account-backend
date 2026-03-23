package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kg.nurtelecom.web_system_personal_account.profile.enums.ProfileCurrency;

import java.math.BigDecimal;

public record BalanceDto(

        @NotNull
        BigDecimal amount,

        @NotBlank
        ProfileCurrency currency
) {
}
