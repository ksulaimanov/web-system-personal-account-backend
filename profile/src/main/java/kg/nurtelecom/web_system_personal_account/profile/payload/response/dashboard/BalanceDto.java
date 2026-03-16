package kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BalanceDto(@NotNull BigDecimal amount, @NotBlank String currency) {}
